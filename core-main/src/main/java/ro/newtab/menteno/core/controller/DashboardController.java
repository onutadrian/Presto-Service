package ro.newtab.menteno.core.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.math3.util.Precision;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.service.WorkOrderService;
import ro.newtab.menteno.core.common.service.WorkOrderStatisticsService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.dto.response.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.StreamSupport;

@RestController
@CrossOrigin
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Log4j2
public class DashboardController {
    private final WorkOrderService workOrderService;
    private final WorkOrderStatisticsService workOrderStatisticsService;
    private final UserService userService;
    private final TranslationService translationService;

    @GetMapping(produces = "application/json", path = "/statistics/status")
    public ResponseEntity<StatusTimeChartResponse> getStatusTimeChart(Authentication auth, @RequestParam(value = "date", required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userService.find(userDetails.getUsername());

        LocalDate dateToUse;
        if (date != null) {
            dateToUse = LocalDate.parse(date);
        } else {
            dateToUse = LocalDate.now();
        }

        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
        }

        StatusTimeChartResponse response = new StatusTimeChartResponse();

        List<String> barChartLabels = new ArrayList<>();
        Map<Integer, Short> resolvedMap = new HashMap<>();
        Map<Integer, Short> inProgressMap = new HashMap<>();
        Map<Integer, Short> assignedMap = new HashMap<>();
        for (int i = 0; i < 24; i++) {
            String hour = String.format("%02d", i);
            barChartLabels.add(hour);
            resolvedMap.put(i, (short) 0);
            inProgressMap.put(i, (short) 0);
            assignedMap.put(i, (short) 0);
        }
        response.setBarChartLabels(barChartLabels);

        Iterable<WorkOrderStatistic> statistics = workOrderStatisticsService.retrieveStatisticsForDate(dateToUse, user.getSelectedLocation(), userTenantLocation != null ? userTenantLocation.getCategory().getId() : null);

        for (WorkOrderStatistic currentDayStatistic : statistics) {
            int hour = currentDayStatistic.getId().getCaptureTime().getHour();
            resolvedMap.put(hour, (short) (currentDayStatistic.getStatusResolved() + resolvedMap.get(hour)));
            inProgressMap.put(hour, (short) (currentDayStatistic.getStatusStarted() + inProgressMap.get(hour)));
            assignedMap.put(hour, (short) (currentDayStatistic.getStatusAssigned() + assignedMap.get(hour)));
        }

        List<StatusTimeChartDataResponse> barChartData = new ArrayList<>();
        StatusTimeChartDataResponse assigned = new StatusTimeChartDataResponse();
        assigned.setLabel(WorkOrderStatus.ASSIGNED.name());
        assigned.setData(assignedMap.values());
        barChartData.add(assigned);
        StatusTimeChartDataResponse started = new StatusTimeChartDataResponse();
        started.setLabel(WorkOrderStatus.STARTED.name());
        started.setData(inProgressMap.values());
        barChartData.add(started);
        StatusTimeChartDataResponse resolved = new StatusTimeChartDataResponse();
        resolved.setLabel(WorkOrderStatus.RESOLVED.name());
        resolved.setData(resolvedMap.values());
        barChartData.add(resolved);

        response.setBarChartData(barChartData);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", path = "/team-activity")
    public ResponseEntity<TeamActivityResponse> getTeamActivity(Authentication auth, @RequestParam(required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());
        TeamActivityResponse response = new TeamActivityResponse();

        LocalDate dateToUse;
        if (date != null) {
            dateToUse = LocalDate.parse(date);
        } else {
            dateToUse = LocalDate.now();
        }

        boolean isAdmin = false;
        for (Role role : authUser.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        List<User> randomTeam = new ArrayList<>();
        Integer selectedCategory = null;
        if (!isAdmin) {
            Set<UserTenantLocation> userTenantLocations = authUser.getLocations();
            for (UserTenantLocation userTenantLocation : userTenantLocations) {
                if (userTenantLocation.getLocation().getId().equals(authUser.getSelectedLocation())) {
                    randomTeam = userService.getRandomUsersInLocation(userDetails.getTenantId(), 10, authUser.getSelectedLocation(), userTenantLocation.getCategory().getId());
                    selectedCategory = userTenantLocation.getCategory().getId();
                    break;
                }
            }
        } else {
            randomTeam = userService.getRandomUsers(userDetails.getTenantId(), 10);
        }

        List<TeamMemberStatusResponse> team = new ArrayList<>();
        for (User user : randomTeam) {
            TeamMemberStatusResponse teamMemberStatusResponse = new TeamMemberStatusResponse();
            teamMemberStatusResponse.setName(user.getFirstName());
            teamMemberStatusResponse.setStatus(userService.getStatus(user));
            teamMemberStatusResponse.setProfileImage(user.getProfileImage());
            team.add(teamMemberStatusResponse);
        }

        List<WorkOrderHistory> workOrderHistories = workOrderService.findLatestWork(userDetails.getTenantId(), dateToUse, authUser.getSelectedLocation(), selectedCategory);
        List<ActivitySummaryResponse> activities = new ArrayList<>();
        for (WorkOrderHistory workOrderHistory : workOrderHistories) {
            ActivitySummaryResponse activitySummaryResponse = new ActivitySummaryResponse();
            activitySummaryResponse.setDate(workOrderHistory.getCreationDate().toString());
            activitySummaryResponse.setWorkOrderId(workOrderHistory.getWorkOrder().getId());
            if (workOrderHistory.getModifiedBy() != null) {
                activitySummaryResponse.setProfileImage(workOrderHistory.getModifiedBy().getProfileImage());
                activitySummaryResponse.setWorkOrderStatus(workOrderHistory.getStatus());
                activitySummaryResponse.setWorkOrderId(workOrderHistory.getWorkOrder().getId());
                activitySummaryResponse.setUserName(workOrderHistory.getModifiedBy().getFirstName() + " " + workOrderHistory.getModifiedBy().getLastName());

                if (workOrderHistory.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                    Optional<WorkOrderHistory> startedWO = workOrderService.findStartOfWork(workOrderHistory.getWorkOrder());
                    if (startedWO.isPresent()) {
                        long minutesDifference = ChronoUnit.MINUTES.between(startedWO.get().getCreationDate(), workOrderHistory.getCreationDate());
                        activitySummaryResponse.setResolutionTime(minutesDifference);
                    }
                }

                activities.add(activitySummaryResponse);
            } else {
                activitySummaryResponse.setWorkOrderStatus(workOrderHistory.getStatus());
                activitySummaryResponse.setWorkOrderId(workOrderHistory.getWorkOrder().getId());
                activitySummaryResponse.setUserName("Menteno");
                activities.add(activitySummaryResponse);
            }
        }


        response.setTeam(team);
        response.setActivities(activities);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", path = "/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(Authentication auth, @RequestParam(required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userService.find(userDetails.getUsername());

        boolean today = false;
        LocalDate parsedDate;
        if (date != null) {
            parsedDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
            if (parsedDate.isEqual(LocalDate.now())) {
                today = true;
            }
        } else {
            parsedDate = LocalDate.now();
            today = true;
        }

        Iterable<WorkOrder> workOrders = new ArrayList<>();
        Iterable<WorkOrder> resolvedWorkOrders;

        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
        }

        if (today) {
            List<WorkOrderStatus> statusList = new ArrayList<>();
            statusList.add(WorkOrderStatus.ASSIGNED);
            statusList.add(WorkOrderStatus.STARTED);

            workOrders = workOrderService.findByStatusListCategoryAndDateAndTenant(statusList, userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, parsedDate, user.getTenantId(), user.getSelectedLocation());
        }
        resolvedWorkOrders = workOrderService.findByStatusCategoryAndDateAndTenant(WorkOrderStatus.RESOLVED, userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, parsedDate, user.getTenantId(), user.getSelectedLocation());

        DashboardSummaryResponse response = new DashboardSummaryResponse();
        Map<WorkOrderStatus, List<WorkOrderListResponse>> results = new HashMap<>();

        results.put(WorkOrderStatus.ASSIGNED, new ArrayList<>());
        results.put(WorkOrderStatus.STARTED, new ArrayList<>());
        results.put(WorkOrderStatus.RESOLVED, new ArrayList<>());
        addOrders(user.getLanguage(), workOrders, results);
        addOrders(user.getLanguage(), resolvedWorkOrders, results);

        response.setResults(results);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", path = "/stats")
    public ResponseEntity<WorkOrderStatsResponse> getDashboardStats(Authentication auth, @RequestParam(required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userService.find(userDetails.getUsername());
        WorkOrderStatsResponse response = new WorkOrderStatsResponse();

        LocalDate parsedDate;
        if (date != null) {
            parsedDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        } else {
            parsedDate = LocalDate.now();
        }

        LocalDate today = LocalDate.now();
        LocalTime currentTime;
        if (parsedDate.isEqual(today)) {
            currentTime = LocalTime.now().withMinute(0).withSecond(0).withNano(0);
        } else {
            currentTime = LocalTime.of(23, 0);
        }

        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
        }
        Iterable<WorkOrderStatistic> previousDayStatistics = workOrderStatisticsService.retrieveStatisticsForDateTimeLocation(parsedDate.minusDays(1), currentTime, user.getSelectedLocation(), userTenantLocation != null ? userTenantLocation.getCategory().getId() : null);
        Iterable<WorkOrderStatistic> currentDayStatistics = workOrderStatisticsService.retrieveStatisticsForDateTimeLocation(parsedDate, currentTime, user.getSelectedLocation(), userTenantLocation != null ? userTenantLocation.getCategory().getId() : null);
        List<WorkOrderStatistic> previousDayStatisticsList = StreamSupport.stream(previousDayStatistics.spliterator(), false).toList();
        List<WorkOrderStatistic> currentDayStatisticsList = StreamSupport.stream(currentDayStatistics.spliterator(), false).toList();

        short resolved = 0;
        short previousResolved = 0;
        Double resolvedPercent = null;
        short late = 0;
        short previousLate = 0;
        Double latePercent = null;
        short inProgress = 0;
        short previousInProgress = 0;
        Double inProgressPercent = null;
        short waiting = 0;
        short previousWaiting = 0;
        Double waitingPercent = null;

        if (!currentDayStatisticsList.isEmpty()) {
            if (!isAdmin) {
                WorkOrderStatistic currentWorkOrderStatistic = currentDayStatisticsList.get(0);
                resolved = currentWorkOrderStatistic.getStatusResolved();
                late = currentWorkOrderStatistic.getStatusLate();
                inProgress = currentWorkOrderStatistic.getStatusStarted();
                waiting = currentWorkOrderStatistic.getStatusAssigned();
            } else {
                for (WorkOrderStatistic currentDayStatistic : currentDayStatisticsList) {
                    resolved += currentDayStatistic.getStatusResolved();
                    late += currentDayStatistic.getStatusLate();
                    inProgress += currentDayStatistic.getStatusStarted();
                    waiting += currentDayStatistic.getStatusAssigned();
                }
            }
        }

        if (!previousDayStatisticsList.isEmpty()) {
            if (!isAdmin) {
                WorkOrderStatistic previousWorkOrderStatistic = previousDayStatisticsList.get(0);
                previousResolved = previousWorkOrderStatistic.getStatusResolved();
                previousLate = previousWorkOrderStatistic.getStatusLate();
                previousInProgress = previousWorkOrderStatistic.getStatusStarted();
                previousWaiting = previousWorkOrderStatistic.getStatusAssigned();
            } else {
                for (WorkOrderStatistic currentDayStatistic : previousDayStatisticsList) {
                    previousResolved += currentDayStatistic.getStatusResolved();
                    previousLate += currentDayStatistic.getStatusLate();
                    previousInProgress += currentDayStatistic.getStatusStarted();
                    previousWaiting += currentDayStatistic.getStatusAssigned();
                }
            }
        }

        if (previousResolved != 0) {
            resolvedPercent = Precision.round(((double) (resolved - previousResolved) / previousResolved) * 100, 2);
        }
        if (previousLate != 0) {
            latePercent = Precision.round(((double) (late - previousLate) / previousLate) * 100, 2);
        }
        if (previousInProgress != 0) {
            inProgressPercent = Precision.round(((double) (inProgress - previousInProgress) / previousInProgress) * 100, 2);
        }
        if (previousWaiting != 0) {
            waitingPercent = Precision.round(((double) (waiting - previousWaiting) / previousWaiting) * 100, 2);
        }

        response.setResolved(resolved);
        response.setPreviousResolved(previousResolved);
        response.setResolvedPercent(resolvedPercent);

        response.setLate(late);
        response.setPreviousLate(previousLate);
        response.setLatePercent(latePercent);

        response.setInProgress(inProgress);
        response.setPreviousInProgress(previousInProgress);
        response.setInProgressPercent(inProgressPercent);

        response.setWaiting(waiting);
        response.setPreviousWaiting(previousWaiting);
        response.setWaitingPercent(waitingPercent);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", path = "/statistics/severity")
    public ResponseEntity<StatusTimeChartResponse> getSeverityStatistics(Authentication auth, @RequestParam(value = "date", required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userService.find(userDetails.getUsername());

        LocalDate dateToUse;
        if (date != null) {
            dateToUse = LocalDate.parse(date);
        } else {
            dateToUse = LocalDate.now();
        }

        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
        }

        StatusTimeChartResponse response = new StatusTimeChartResponse();

        List<String> barChartLabels = new ArrayList<>();
        Map<Integer, Short> urgentMap = new HashMap<>();
        Map<Integer, Short> normalMap = new HashMap<>();

        for (int i = 0; i < 24; i++) {
            String hour = String.format("%02d", i);
            barChartLabels.add(hour);
            urgentMap.put(i, (short) 0);
            normalMap.put(i, (short) 0);
        }
        response.setBarChartLabels(barChartLabels);

        Iterable<WorkOrderStatistic> statistics = workOrderStatisticsService.retrieveStatisticsForDate(dateToUse, user.getSelectedLocation(), userTenantLocation != null ? userTenantLocation.getCategory().getId() : null);
        for (WorkOrderStatistic currentDayStatistic : statistics) {
            int hour = currentDayStatistic.getId().getCaptureTime().getHour();
            urgentMap.put(hour, (short) (currentDayStatistic.getPriorityUrgent() + urgentMap.get(hour)));
            normalMap.put(hour, (short) (currentDayStatistic.getPriorityNormal() + normalMap.get(hour)));
        }

        List<StatusTimeChartDataResponse> barChartData = new ArrayList<>();
        StatusTimeChartDataResponse urgent = new StatusTimeChartDataResponse();
        urgent.setLabel(WorkOrderPriority.URGENT.name());
        urgent.setData(urgentMap.values());
        barChartData.add(urgent);
        StatusTimeChartDataResponse normal = new StatusTimeChartDataResponse();
        normal.setLabel(WorkOrderPriority.NORMAL.name());
        normal.setData(normalMap.values());
        barChartData.add(normal);

        response.setBarChartData(barChartData);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", path = "/statistics/efficiency")
    public ResponseEntity<DashboardEfficiencyResponse> getEfficiencyStatistics(Authentication auth, @RequestParam(required = false) String date) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User user = userService.find(userDetails.getUsername());

        LocalDate dateToUse;
        if (date != null) {
            dateToUse = LocalDate.parse(date);
        } else {
            dateToUse = LocalDate.now();
        }

        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
        }


        Iterable<WorkOrder> resolvedWorkOrders = workOrderService.findByStatusCategoryAndDateAndTenant(WorkOrderStatus.RESOLVED, userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, dateToUse, user.getTenantId(), user.getSelectedLocation());
        EfficiencyResult currentEfficiency = calculateEfficiency(resolvedWorkOrders);

        Iterable<WorkOrder> previousResolvedWorkOrders = workOrderService.findByStatusCategoryAndDateAndTenant(WorkOrderStatus.RESOLVED, userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, dateToUse.minusDays(1), user.getTenantId(), user.getSelectedLocation());
        EfficiencyResult previousEfficiency = calculateEfficiency(previousResolvedWorkOrders);

        DashboardEfficiencyResponse response = new DashboardEfficiencyResponse();
        response.setTimeToSolveNormal(Precision.round((double) currentEfficiency.getEfficiencyNormal() / 60, 2));
        response.setTimeToSolveUrgent(currentEfficiency.getEfficiencyUrgent());

        if (previousEfficiency.getEfficiencyNormal() != 0) {
            response.setNormalPercent(Precision.round((double) (currentEfficiency.getEfficiencyNormal() - previousEfficiency.getEfficiencyNormal()) / previousEfficiency.getEfficiencyNormal() * 100, 2));
        }

        if (previousEfficiency.getEfficiencyUrgent() != 0) {
            response.setUrgentPercent(Precision.round((double) (currentEfficiency.getEfficiencyUrgent() - previousEfficiency.getEfficiencyUrgent()) / previousEfficiency.getEfficiencyUrgent() * 100, 2));
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private EfficiencyResult calculateEfficiency(Iterable<WorkOrder> workOrders) {
        long totalTimeUrgent = 0;
        long totalTimeNormal = 0;
        int countUrgent = 0;
        int countNormal = 0;
        for (WorkOrder workOrder : workOrders) {
            LocalDateTime startTime = null;
            LocalDateTime endTime = null;
            for (WorkOrderHistory workOrderHistory : workOrder.getHistory()) {
                if (workOrderHistory.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                    endTime = workOrderHistory.getCreationDate();
                }

                if (workOrderHistory.getStatus().equals(WorkOrderStatus.ASSIGNED)) {
                    startTime = workOrderHistory.getCreationDate();
                }
            }

            if (startTime != null && endTime != null) {
                if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                    totalTimeNormal += ChronoUnit.MINUTES.between(startTime, endTime);
                    countNormal++;
                } else {
                    totalTimeUrgent += ChronoUnit.MINUTES.between(startTime, endTime);
                    countUrgent++;
                }
            }
        }

        EfficiencyResult efficiencyResult = new EfficiencyResult();
        if (countNormal != 0) {
            efficiencyResult.setEfficiencyNormal(totalTimeNormal / countNormal);
        }
        if (countUrgent != 0) {
            efficiencyResult.setEfficiencyUrgent(totalTimeUrgent / countUrgent);
        }

        return efficiencyResult;
    }

    private void addOrders(String language, Iterable<WorkOrder> workOrders, Map<WorkOrderStatus, List<WorkOrderListResponse>> results) {
        for (WorkOrder workOrder : workOrders) {
            List<WorkOrderListResponse> workOrderSummaryResponseList;
            if (!results.containsKey(workOrder.getStatus())) {
                workOrderSummaryResponseList = new ArrayList<>();
                results.put(workOrder.getStatus(), workOrderSummaryResponseList);
            } else {
                workOrderSummaryResponseList = results.get(workOrder.getStatus());
            }

            workOrderSummaryResponseList.add(workOrder.toListResponse(language, false));
        }
    }
}
