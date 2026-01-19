package ro.newtab.menteno.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.service.DocumentService;
import ro.newtab.menteno.core.common.service.TenantLocationService;
import ro.newtab.menteno.core.common.service.TenantService;
import ro.newtab.menteno.core.common.service.WorkOrderService;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.dto.CategoryCount;
import ro.newtab.menteno.core.dto.RoomCount;
import ro.newtab.menteno.core.dto.request.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@CrossOrigin
@RequestMapping("/reports")
@RequiredArgsConstructor
@Log4j2
public class ReportController {

    private final WorkOrderService workOrderService;
    private final UserService userService;
    private final DocumentService documentService;
    private final TenantLocationService tenantLocationService;
    private final TenantService tenantService;

    private LocalDateTime getCreationDateByStatus(List<WorkOrderHistory> workOrderHistory, WorkOrderStatus status) {
        Optional<LocalDateTime> creationDateOptional = workOrderHistory.stream()
                .filter(history -> history.getStatus() == status)
                .map(WorkOrderHistory::getCreationDate)
                .findFirst();

        return creationDateOptional.orElse(null);
    }

    private List<CategoryCount> getTopCategoryCounts(Iterable<WorkOrder> workOrders) {
        Map<TenantCategory, Long> categoryCounts = StreamSupport.stream(workOrders.spliterator(), false)
                .collect(Collectors.groupingBy(WorkOrder::getCategory, Collectors.counting()));

        return categoryCounts.entrySet().stream()
                .sorted(Map.Entry.<TenantCategory, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> new CategoryCount(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private List<RoomCount> getTopRoomCounts(Iterable<WorkOrder> workOrders) {
        Map<TenantLocationFloorRoom, Long> roomCounts = StreamSupport.stream(workOrders.spliterator(), false)
                .collect(Collectors.groupingBy(WorkOrder::getRoom, Collectors.counting()));

        return roomCounts.entrySet().stream()
                .sorted(Map.Entry.<TenantLocationFloorRoom, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> new RoomCount(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<Resource> create(Principal principal, @Valid @RequestBody CreateReportRequest createReportRequest) throws Exception {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(user.getSelectedLocation(), tenant);

        DateTimeFormatter defaultFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate startDate = LocalDate.parse(createReportRequest.getStartDate(), defaultFormatter);
        LocalDate endDate = LocalDate.parse(createReportRequest.getEndDate(), defaultFormatter);
        Iterable<WorkOrder> workOrders = workOrderService.getAllInPeriodAndLocation(startDate, endDate, user.getTenantId(), createReportRequest.getUsers(), createReportRequest.getCategories(), user.getSelectedLocation());

        Map<TenantCategory, Set<WorkOrder>> categoryListMap = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy");
        int wot = 0, won = 0, wou = 0;
        long assignedStartUrgent = 0, assignedStartNormal = 0, startEndUrgent = 0, startEndNormal = 0;
        for (WorkOrder workOrder : workOrders) {
            wot++;
            long minutesFromAssignedToStart = calculateMinutesFromAssignedToStart(workOrder.getHistory());
            long minutesFromStartToFinish = calculateMinutesFromStartToFinish(workOrder.getHistory());
            if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                won++;
                assignedStartNormal += minutesFromAssignedToStart;
                startEndNormal += minutesFromStartToFinish;
            } else {
                wou++;
                assignedStartUrgent += minutesFromAssignedToStart;
                startEndUrgent += minutesFromStartToFinish;
            }

            if (!categoryListMap.containsKey(workOrder.getCategory())) {
                categoryListMap.put(workOrder.getCategory(), new HashSet<>());
            }

            categoryListMap.get(workOrder.getCategory()).add(workOrder);
        }

        CreateReportDataRequest createReportDataRequest = new CreateReportDataRequest();
        LocalDate now = LocalDate.now();
        createReportDataRequest.setToday(now.format(formatter));
        createReportDataRequest.setStartDate(createReportRequest.getStartDate());
        createReportDataRequest.setEndDate(createReportRequest.getEndDate());
        if (tenantLocation.getLogoImageContent() != null) {
            createReportDataRequest.setLogo(generateLogoImage(tenantLocation.getLogoImageContent()));
        }

        createReportDataRequest.setWot(wot);
        createReportDataRequest.setWou(wou);
        createReportDataRequest.setWon(won);

        createReportDataRequest.setAsu(wou != 0 ? assignedStartUrgent / wou : 0);
        createReportDataRequest.setAsn(won != 0 ? assignedStartNormal / won : 0);
        createReportDataRequest.setSeu(wou != 0 ? startEndUrgent / wou : 0);
        createReportDataRequest.setSen(won != 0 ? startEndNormal / won : 0);

        List<CategoryCount> topCategoryCounts = getTopCategoryCounts(workOrders);
        List<RoomCount> topRoomCounts = getTopRoomCounts(workOrders);

        for (CategoryCount cc : topCategoryCounts) {
            CategoryChartElement categoryChartElement = new CategoryChartElement();
            categoryChartElement.setName(cc.getCategory().toSearchResponse(user.getLanguage()).getName());
            categoryChartElement.setCount(cc.getCount());

            createReportDataRequest.getCat().add(categoryChartElement);
        }

        for (RoomCount roomCount : topRoomCounts) {
            RoomsChartElement roomsChartElement = new RoomsChartElement();
            roomsChartElement.setNumber(roomCount.getRoom().getName());
            roomsChartElement.setCount(roomCount.getCount());
            createReportDataRequest.getRooms().add(roomsChartElement);
        }


        for (Map.Entry<TenantCategory, Set<WorkOrder>> entry : categoryListMap.entrySet()) {
            TenantCategory key = entry.getKey();
            Set<WorkOrder> value = entry.getValue();

            ReportCategory reportCategory = new ReportCategory();
            reportCategory.setName(key.toSearchResponse(user.getLanguage()).getName());

            int cwot = 0, cwon = 0, cwou = 0;
            long cAssignedStartUrgent = 0, cAssignedStartNormal = 0, cStartEndUrgent = 0, cStartEndNormal = 0;
            Map<User, UserReportDetailInformation> categoryUsers = new HashMap<>();
            if (value != null) {
                for (WorkOrder workOrder : value) {
                    cwot++;
                    long minutesFromAssignedToStart = calculateMinutesFromAssignedToStart(workOrder.getHistory());
                    long minutesFromStartToFinish = calculateMinutesFromStartToFinish(workOrder.getHistory());
                    if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                        cwon++;
                        cAssignedStartNormal += minutesFromAssignedToStart;
                        cStartEndNormal += minutesFromStartToFinish;
                    } else {
                        cwou++;
                        cAssignedStartUrgent += minutesFromAssignedToStart;
                        cStartEndUrgent += minutesFromStartToFinish;
                    }

                    if (!categoryListMap.containsKey(workOrder.getCategory())) {
                        categoryListMap.put(workOrder.getCategory(), new HashSet<>());
                    }

                    categoryListMap.get(workOrder.getCategory()).add(workOrder);

                    for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
                        if (!categoryUsers.containsKey(workOrderUser.getId().getUser())) {
                            categoryUsers.put(workOrderUser.getId().getUser(), new UserReportDetailInformation());
                        }

                        UserReportDetailInformation userInfo = categoryUsers.get(workOrderUser.getId().getUser());
                        if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                            userInfo.setTotalNormalWorkOrders(userInfo.getTotalNormalWorkOrders() + 1);
                            if (workOrderUser.getStartedAt() != null && workOrderUser.getFinishedAt() != null) {
                                userInfo.setTotalNormalMinutesStartToEnd(userInfo.getTotalNormalMinutesStartToEnd() + workOrderUser.getDuration());
                            }
                            if (workOrderUser.getStartedAt() != null && workOrderUser.getAssignedAt() != null) {
                                userInfo.setTotalNormalMinutesAssignedToStart(userInfo.getTotalNormalMinutesAssignedToStart() + workOrderUser.getAssignedToStart());
                            }
                        } else {
                            userInfo.setTotalUrgentWorkOrders(userInfo.getTotalUrgentWorkOrders() + 1);
                            if (workOrderUser.getStartedAt() != null && workOrderUser.getFinishedAt() != null) {
                                userInfo.setTotalUrgentMinutesStartToEnd(userInfo.getTotalUrgentMinutesStartToEnd() + workOrderUser.getDuration());
                            }
                            if (workOrderUser.getStartedAt() != null && workOrderUser.getAssignedAt() != null) {
                                userInfo.setTotalUrgentMinutesAssignedToStart(userInfo.getTotalUrgentMinutesAssignedToStart() + workOrderUser.getAssignedToStart());
                            }
                        }
                    }
                }
            }

            reportCategory.setT(cwot);
            reportCategory.setU(cwou);
            reportCategory.setN(cwon);
            reportCategory.setAsu(cwou != 0 ? cAssignedStartUrgent / cwou : 0);
            reportCategory.setAsn(cwon != 0 ? cAssignedStartNormal / cwon : 0);
            reportCategory.setSeu(cwou != 0 ? cStartEndUrgent / cwou : 0);
            reportCategory.setSen(cwon != 0 ? cStartEndNormal / cwon : 0);

            for (Map.Entry<User, UserReportDetailInformation> userEntry : categoryUsers.entrySet()) {
                User keyUser = userEntry.getKey();
                UserReportDetailInformation info = userEntry.getValue();
                CategoryUserChartElement usr = new CategoryUserChartElement();
                usr.setName(keyUser.getFirstName() + " " + keyUser.getLastName());
                usr.setAsu(info.getTotalUrgentWorkOrders() != 0 ? info.getTotalUrgentMinutesAssignedToStart() / info.getTotalUrgentWorkOrders() : 0);
                usr.setAsn(info.getTotalNormalWorkOrders() != 0 ? info.getTotalNormalMinutesAssignedToStart() / info.getTotalNormalWorkOrders() : 0);
                usr.setSeu(info.getTotalUrgentWorkOrders() != 0 ? info.getTotalUrgentMinutesStartToEnd() / info.getTotalUrgentWorkOrders() : 0);
                usr.setSen(info.getTotalNormalWorkOrders() != 0 ? info.getTotalNormalMinutesStartToEnd() / info.getTotalNormalWorkOrders() : 0);
                reportCategory.getUs().add(usr);
            }

            createReportDataRequest.getCt().add(reportCategory);
        }

        return documentService.downloadReport(createReportDataRequest, user.getLanguage());
    }

    private long calculateMinutesFromAssignedToStart(List<WorkOrderHistory> workOrderHistory) {
        LocalDateTime assignedCreationDate = getCreationDateByStatus(workOrderHistory, WorkOrderStatus.ASSIGNED);
        LocalDateTime startedCreationDate = getCreationDateByStatus(workOrderHistory, WorkOrderStatus.STARTED);

        if (assignedCreationDate != null && startedCreationDate != null) {
            return differenceInMinutes(assignedCreationDate, startedCreationDate);
        } else {
            return 0;
        }
    }

    private long calculateMinutesFromStartToFinish(List<WorkOrderHistory> workOrderHistory) {
        LocalDateTime startedCreationDate = getCreationDateByStatus(workOrderHistory, WorkOrderStatus.STARTED);
        LocalDateTime resolvedCreationDate = getCreationDateByStatus(workOrderHistory, WorkOrderStatus.RESOLVED);

        if (startedCreationDate != null && resolvedCreationDate != null) {
            return differenceInMinutes(startedCreationDate, resolvedCreationDate);
        } else {
            return 0;
        }
    }

    private long differenceInMinutes(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        return ChronoUnit.MINUTES.between(dateTime1, dateTime2);
    }

    private BufferedImage generateLogoImage(byte[] content) throws Exception {
        byte[] data = ImageLib.decompressBytes(content);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Thumbnails.of(inputStream).size(100, 50).toOutputStream(os);

        return convertByteArrayToBufferedImage(new ByteArrayInputStream(os.toByteArray()));
    }

    private BufferedImage convertByteArrayToBufferedImage(ByteArrayInputStream buffer) throws IOException {
        BufferedImage bufferedImage = ImageIO.read(buffer);
        buffer.close();

        return bufferedImage;
    }
}
