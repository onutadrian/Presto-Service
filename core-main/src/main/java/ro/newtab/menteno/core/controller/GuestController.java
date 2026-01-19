package ro.newtab.menteno.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.BucketNotFoundException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.*;
import ro.newtab.menteno.core.common.service.impl.PushNotificationService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.repository.TenantLocationFloorRoomRepository;
import ro.newtab.menteno.core.db.repository.WorkOrderUserRepository;
import ro.newtab.menteno.core.dto.WorkOrderDTO;
import ro.newtab.menteno.core.dto.request.CreateGuestWorkOrderRequest;
import ro.newtab.menteno.core.dto.response.GuestLocationData;
import ro.newtab.menteno.core.dto.response.LocationImageResponse;
import ro.newtab.menteno.core.dto.response.TenantCategorySearchResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

@RestController
@CrossOrigin
@RequestMapping("/guest")
@RequiredArgsConstructor
@Log4j2
public class GuestController {
    private final TenantService tenantService;
    private final TenantLocationFloorRoomRepository tenantLocationFloorRoomRepository;
    private final TenantCategoryService tenantCategoryService;
    private final FileStorageService fileStorageService;
    private final AppProperties appProperties;
    private final UserService userService;
    private final WorkOrderService workOrderService;
    private final WorkOrderUserRepository workOrderUserRepository;
    private final WorkOrderStatisticsService workOrderStatisticsService;
    private final TranslationService translationService;

    @GetMapping(produces = "application/json", path = "/location")
    public ResponseEntity<GuestLocationData> getGuestLocation(@RequestParam String code, @RequestParam String lang) throws EntityNotFoundException {
        TenantLocationFloorRoom room = tenantLocationFloorRoomRepository.findByQrCode(code);

        if (room != null && room.getTenantLocationFloor() != null) {
            GuestLocationData response = new GuestLocationData();
            List<TenantCategorySearchResponse> categories = new ArrayList<>();
            for (TenantCategory tenantCategory : room.getTenantLocationFloor().getTenantLocation().getCategories()) {
                categories.add(tenantCategory.toSearchResponse(lang));
            }

            TenantLocation tenantLocation = room.getTenantLocationFloor().getTenantLocation();
            if (tenantLocation.getLogoImageContent() != null) {
                LocationImageResponse locationImageResponse = new LocationImageResponse();
                locationImageResponse.setLogoImageName(UUID.randomUUID().toString());
                locationImageResponse.setLogoImageType(tenantLocation.getLogoImageType());
                locationImageResponse.setLogoImageContent(ImageLib.decompressBytes(tenantLocation.getLogoImageContent()));

                response.setLogo(locationImageResponse);
            }

            response.setCategories(categories);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } else throw new EntityNotFoundException("Invalid room code");
    }

    @PostMapping(value = "/work-orders")
    public ResponseEntity<WorkOrderDTO> createWorkOrder(@Valid @ModelAttribute CreateGuestWorkOrderRequest createWorkOrderRequest, @RequestParam(value = "images", required = false) List<MultipartFile> images) throws EntityNotFoundException, IOException, BucketNotFoundException, BadRequestException {

        TenantLocationFloorRoom room = tenantLocationFloorRoomRepository.findByQrCode(createWorkOrderRequest.getCode());

        if (room != null && room.getTenantLocationFloor() != null) {
            UUID tenantId = room.getTenantLocationFloor().getTenantLocation().getTenant().getId();
            Tenant tenant = tenantService.findById(tenantId);
            UUID locationId = room.getTenantLocationFloor().getTenantLocation().getId();

            WorkOrder workOrder = new WorkOrder();
            workOrder.setDescription(createWorkOrderRequest.getDescription());
            workOrder.setTenantId(tenantId);
            if (createWorkOrderRequest.isUrgent()) {
                workOrder.setPriority(WorkOrderPriority.URGENT);
            } else {
                workOrder.setPriority(WorkOrderPriority.NORMAL);
            }
            workOrder.setRoom(room);
            workOrder.setLastModified(LocalDateTime.now());
            workOrder.setLocation(locationId);

            TenantCategory tenantCategory = tenantCategoryService.findById(createWorkOrderRequest.getCategory());
            workOrder.setCategory(tenantCategory);

            if (images != null && !images.isEmpty()) {
                for (MultipartFile image : images) {
                    String fileName = UUID.randomUUID().toString();
                    WorkOrderPhoto workOrderPhoto = new WorkOrderPhoto();
                    workOrderPhoto.setWorkOrder(workOrder);
                    workOrderPhoto.setFileName(fileName);
                    workOrderPhoto.setUploadDate(LocalDateTime.now());
                    workOrderPhoto.setContentType(image.getContentType());

                    fileStorageService.processFileUpload(image.getBytes(), fileName, image.getContentType(), appProperties.getBucket().getFull());

                    ByteArrayOutputStream os = new ByteArrayOutputStream();
                    Thumbnails.of(image.getInputStream())
                            .size(260, 215).toOutputStream(os);

                    fileStorageService.processFileUpload(os.toByteArray(), fileName, image.getContentType(), appProperties.getBucket().getThumbnail());

                    workOrder.addPhoto(workOrderPhoto);
                }
            }


            Iterable<User> users = userService.search(tenantCategory.getId(), null, tenantId);
            autoAssignTeam(workOrder, users);


            if (workOrder.getWorkOrderUsers() != null && !workOrder.getWorkOrderUsers().isEmpty()) {
                WorkOrderHistory workOrderHistoryNew = new WorkOrderHistory();
                workOrderHistoryNew.setCreationDate(LocalDateTime.now());
                workOrderHistoryNew.setStatus(WorkOrderStatus.NEW);
                workOrder.addHistory(workOrderHistoryNew);

                WorkOrderHistory workOrderHistoryAssigned = new WorkOrderHistory();
                workOrderHistoryAssigned.setCreationDate(LocalDateTime.now());
                workOrderHistoryAssigned.setStatus(WorkOrderStatus.ASSIGNED);
                workOrder.setStatus(WorkOrderStatus.ASSIGNED);
                workOrder.addHistory(workOrderHistoryAssigned);

                sendPushNotifications(workOrder, tenant);
            } else {
                throw new BadRequestException("No available team members", ErrorCodeEnum.NO_AVAILABLE_TEAM_MEMBERS.getValue());
            }

            workOrder = workOrderService.save(workOrder);
            workOrderStatisticsService.saveStatistics(tenantId);

            return new ResponseEntity<>(workOrder.toDTO(tenant.getDefaultLanguage(), false, true), HttpStatus.CREATED);
        } else {
            throw new EntityNotFoundException("Invalid room code");
        }
    }

    private void autoAssignTeam(WorkOrder workOrder, Iterable<User> users) {
        List<User> userList = StreamSupport.stream(users.spliterator(), false).toList();
        List<User> availableUsers = new ArrayList<>();
        for (User u : userList) {
            if (!userService.getStatus(u).equals(TeamMemberStatus.INACTIVE)) {
                availableUsers.add(u);
            }

        }

        User bestCandidate = null;
        long minWorkload = Long.MAX_VALUE;

        for (User user : availableUsers) {
            long userWorkload = calculateWorkload(user);
            if (userWorkload < minWorkload) {
                minWorkload = userWorkload;
                bestCandidate = user;
            }
        }
        if (bestCandidate != null) {
            workOrder.addWorkOrderUser(bestCandidate);
        }
    }

    private long calculateWorkload(User user) {
        return workOrderUserRepository.findOngoingWorkOrdersForUser(user.getId());
    }

    private void sendPushNotifications(WorkOrder workOrder, Tenant tenant) {
        PushNotificationService pushNotificationService = new PushNotificationService();
        for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
            try {
                User teamMember = workOrderUser.getId().getUser();
                pushNotification(workOrder, tenant, pushNotificationService, teamMember);
            } catch (Exception e) {
                log.error("Cannot send push notifications");
            }
        }
    }

    private void pushNotification(WorkOrder workOrder, Tenant tenant, PushNotificationService pushNotificationService, User user) throws Exception {
        if (user.getPushNotificationToken() != null) {
            String response = pushNotificationService.sendNotification(translationService.translate("notification.title",
                    new String[]{}, user.getLanguage() != null ? user.getLanguage() : tenant.getDefaultLanguage()), translationService.translate("notification.body",
                    new String[]{workOrder.getDescription()}, user.getLanguage() != null ? user.getLanguage() : tenant.getDefaultLanguage()), user.getPushNotificationToken());
            log.info("Sent push notification message: " + response);
        }
    }
}
