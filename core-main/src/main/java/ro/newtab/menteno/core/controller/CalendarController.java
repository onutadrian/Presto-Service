package ro.newtab.menteno.core.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.service.WorkOrderService;
import ro.newtab.menteno.core.db.model.UserTenantLocation;
import ro.newtab.menteno.core.db.model.WorkOrder;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;
import ro.newtab.menteno.core.db.projection.WorkOrderCalendarMonthProjection;
import ro.newtab.menteno.core.dto.response.CalendarMonthResponse;
import ro.newtab.menteno.core.dto.response.CalendarWeekResponse;
import ro.newtab.menteno.core.dto.response.WorkOrderListResponse;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/calendar")
@RequiredArgsConstructor
@Log4j2
public class CalendarController {

    private final WorkOrderService workOrderService;
    private final UserService userService;

    @GetMapping(produces = "application/json", value = "/month")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<CalendarMonthResponse>> calendarMonthView(Principal principal, @RequestParam(name = "startDate") String startDateS, @RequestParam(name = "endDate") String endDateS) {
        User user = userService.find(principal.getName());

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

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate startDate = LocalDate.parse(startDateS, formatter);
        LocalDate endDate = LocalDate.parse(endDateS, formatter);
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);


        List<WorkOrderCalendarMonthProjection> workOrdersForCalendarMonth = workOrderService.getWorkOrderCalendarMonth(startDateTime, endDateTime, userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, user.getSelectedLocation());

        List<CalendarMonthResponse> response = new ArrayList<>();
        LocalDate currentDate = startDate.plusDays(0);
        while (currentDate.isBefore(endDate) || currentDate.isEqual(endDate)) {
            CalendarMonthResponse calendarMonthResponse = new CalendarMonthResponse();
            calendarMonthResponse.setDate(currentDate);

            for (WorkOrderCalendarMonthProjection workOrderCalendarMonthProjection : workOrdersForCalendarMonth) {
                if (workOrderCalendarMonthProjection.getWorkOrderDate().equals(currentDate.format(formatter))) {
                    calendarMonthResponse.setCount(workOrderCalendarMonthProjection.getWorkOrderCount());
                    break;
                }
            }

            response.add(calendarMonthResponse);
            currentDate = currentDate.plusDays(1);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/week")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<CalendarWeekResponse>> calendarWeekView(Principal principal, @RequestParam(name = "startDate") String startDateS, @RequestParam(name = "endDate") String endDateS, @RequestParam(name = "priority", required = false) WorkOrderPriority priority) {
        User user = userService.find(principal.getName());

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

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate startDate = LocalDate.parse(startDateS, formatter);
        LocalDate endDate = LocalDate.parse(endDateS, formatter);
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);


        Iterable<WorkOrder> workOrders = workOrderService.findByCategoryAndInterval(user.getTenantId(), userTenantLocation != null ? userTenantLocation.getCategory().getId() : null, startDateTime, endDateTime, priority, user.getSelectedLocation());

        Map<LocalDate, List<WorkOrderListResponse>> results = new HashMap<>();
        LocalDate currentDate = startDate.plusDays(0);
        while (currentDate.isBefore(endDate) || currentDate.isEqual(endDate)) {
            results.put(currentDate, new ArrayList<>());
            currentDate = currentDate.plusDays(1);
        }


        for (WorkOrder workOrder : workOrders) {
            if (results.containsKey(workOrder.getLastModified().toLocalDate())) {
                results.get(workOrder.getLastModified().toLocalDate()).add(workOrder.toListResponse(user.getLanguage(), false));
            }
        }
        List<CalendarWeekResponse> response = new ArrayList<>();
        results.forEach((key, value) -> {
            CalendarWeekResponse calendarWeekResponse = new CalendarWeekResponse();
            calendarWeekResponse.setDate(key);
            calendarWeekResponse.setCount(value.size());
            calendarWeekResponse.setWorkOrders(value);
            response.add(calendarWeekResponse);
        });

        Collections.sort(response);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
