package ro.newtab.menteno.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.*;
import ro.newtab.menteno.core.common.service.impl.PushNotificationService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.repository.WorkOrderUserRepository;
import ro.newtab.menteno.core.dto.WorkOrderDTO;
import ro.newtab.menteno.core.dto.request.ChangePriorityRequest;
import ro.newtab.menteno.core.dto.request.ResolveWorkOrderRequest;
import ro.newtab.menteno.core.dto.request.UpdateWorkOrderTeamRequest;
import ro.newtab.menteno.core.dto.response.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@CrossOrigin
@RequestMapping("/m")
@RequiredArgsConstructor
@Log4j2
public class MobileController {

    private final WorkOrderService workOrderService;
    private final WorkOrderStatisticsService workOrderStatisticsService;
    private final UserService userService;
    private final TenantCategoryService tenantCategoryService;
    private final TenantService tenantService;
    private final WorkOrderUserRepository workOrderUserRepository;
    private final TranslationService translationService;
    private final TenantLocationCategoryService tenantLocationCategoryService;

    @GetMapping(produces = "application/json", value = "/status")
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public ResponseEntity<MobileHeaderInfoResponse> getHeaderInfo(Principal principal) throws EntityNotFoundException {
        User user = userService.find(principal.getName());

        MobileHeaderInfoResponse response = new MobileHeaderInfoResponse();
        List<Long> startedWorkOrdersForUser = workOrderService.getStartedWorkOrderIdForUser(user.getId());
        if (startedWorkOrdersForUser.size() == 1) {
            WorkOrder workOrder = workOrderService.findByIdAndTenant(startedWorkOrdersForUser.get(0), user.getTenantId());
            response.setWorkOrderInProgress(workOrder.toListResponse(user.getLanguage(), false));
        }

        int normal = 0;
        int urgent = 0;
        int waiting = 0;
        int resolved = 0;
        List<WorkOrder> workOrders = workOrderService.findWorkOrderForUser(user.getId());
        for (WorkOrder workOrder : workOrders) {
            if (workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                resolved++;
            } else if (workOrder.getStatus().equals(WorkOrderStatus.ASSIGNED) || workOrder.getStatus().equals(WorkOrderStatus.LATE)) {
                waiting++;
                if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                    normal++;
                } else {
                    urgent++;
                }
            }
        }

        MobileWorkOrderStatusResponse tabs = new MobileWorkOrderStatusResponse();
        tabs.setAssigned(waiting);
        tabs.setResolved(resolved);
        tabs.setNormal(normal);
        tabs.setUrgent(urgent);

        response.setTabs(tabs);
        response.setNewWorkOrders(waiting);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/work-order/{id}/categories/search")
    public ResponseEntity<List<TenantCategorySearchResponse>> searchCategory(Authentication auth, @PathVariable Long id) throws EntityNotFoundException {

        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());

        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, authUser.getTenantId());

        UUID location = workOrder.getLocation();
        List<TenantLocationCategory> categories = new ArrayList<>();
        if (location != null) {
            categories = tenantLocationCategoryService.search(location);
        }

        List<TenantCategorySearchResponse> response = new ArrayList<>();
        for (TenantLocationCategory tenantLocationCategory : categories) {
            TenantCategorySearchResponse tenantCategorySearchResponse = new TenantCategorySearchResponse();
            tenantCategorySearchResponse.setId(tenantLocationCategory.getId().getTenantCategory().getId());

            String translatedName = tenantLocationCategory.getId().getTenantCategory().getTranslations().stream()
                    .filter(t -> t.getLanguage().equals(authUser.getLanguage()))
                    .findFirst()
                    .map(TenantCategoryTranslation::getName)
                    .orElse("N/A");

            tenantCategorySearchResponse.setName(translatedName);

            response.add(tenantCategorySearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/work-orders")
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public ResponseEntity<Map<String, Object>> list(Principal principal, @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String description, @RequestParam(required = false) WorkOrderStatus status, @RequestParam(required = false) WorkOrderPriority priority) {
        User user = userService.find(principal.getName());

        Sort sort = Sort.by("lastModified").descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<WorkOrder> workOrders = workOrderService.getAll(user.getTenantId(), description, status, priority, null, user, pageable);

        List<WorkOrderListResponse> workOrderListResponses = new ArrayList<>();
        for (WorkOrder workOrder : workOrders) {
            workOrderListResponses.add(workOrder.toListResponse(user.getLanguage(), true));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("results", workOrderListResponses);
        response.put("currentPage", workOrders.getNumber());
        response.put("totalItems", workOrders.getTotalElements());
        response.put("totalPages", workOrders.getTotalPages());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/work-orders/{id}")
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public ResponseEntity<WorkOrderDTO> get(Authentication auth, @PathVariable long id) throws EntityNotFoundException {
        User user = userService.find(auth.getName());
        return new ResponseEntity<>(workOrderService.findByIdAndTenant(id, user.getTenantId()).toDTO(user.getLanguage(), false, true), HttpStatus.OK);
    }

    @PutMapping(value = "/work-orders/{id}/start")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public void startWorkOrder(Authentication auth, @PathVariable("id") Long id) throws EntityNotFoundException, BadRequestException {
        User user = userService.find(auth.getName());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());

        boolean userAssigned = false;
        for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
            if (workOrderUser.getId().getUser().getId().longValue() == user.getId().longValue()) {
                userAssigned = true;
                break;
            }
        }

        if (userAssigned) {
            List<Long> startedWorkOrdersForUser = workOrderService.getStartedWorkOrderIdForUser(user.getId());
            if (startedWorkOrdersForUser.isEmpty()) {
                if (workOrder.getStatus().equals(WorkOrderStatus.ASSIGNED) || workOrder.getStatus().equals(WorkOrderStatus.LATE)) {
                    LocalDateTime now = LocalDateTime.now();
                    workOrder.setStatus(WorkOrderStatus.STARTED);
                    workOrder.setLastModified(now);

                    for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
                        workOrderUser.setStartedAt(now);
                    }

                    WorkOrderHistory workOrderHistory = new WorkOrderHistory();
                    workOrderHistory.setCreationDate(LocalDateTime.now());
                    workOrderHistory.setModifiedBy(user);
                    workOrderHistory.setStatus(WorkOrderStatus.STARTED);
                    workOrder.addHistory(workOrderHistory);

                    workOrderService.update(workOrder);
                    workOrderStatisticsService.saveStatistics(user.getTenantId());
                }
            } else {
                throw new BadRequestException("User has another work order in progress", ErrorCodeEnum.ANOTHER_WORK_ORDER_IN_PROGRESS.getValue());
            }
        } else {
            throw new BadRequestException("User is not assigned to the work order", ErrorCodeEnum.USER_NOT_ASSIGNED_TO_WORK_ORDER.getValue());
        }
    }

    @PutMapping(value = "/work-orders/{id}/resolve")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public void finishWorkOrder(Authentication auth, @PathVariable("id") Long id, @RequestBody ResolveWorkOrderRequest request) throws EntityNotFoundException, BadRequestException {
        User user = userService.find(auth.getName());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());

        boolean userAssigned = false;
        for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
            if (workOrderUser.getId().getUser().getId().longValue() == user.getId().longValue()) {
                userAssigned = true;
                break;
            }
        }

        if (userAssigned || isTenantLead(user)) {
            if (workOrder.getStatus().equals(WorkOrderStatus.STARTED)) {
                LocalDateTime now = LocalDateTime.now();
                WorkOrderHistory workOrderHistory = new WorkOrderHistory();
                workOrderHistory.setCreationDate(now);
                workOrderHistory.setModifiedBy(user);
                workOrderHistory.setStatus(WorkOrderStatus.RESOLVED);
                workOrderHistory.setComment(request.getComment());
                workOrder.setStatus(WorkOrderStatus.RESOLVED);
                workOrder.addHistory(workOrderHistory);


                Set<WorkOrderUser> workOrderUsers = workOrder.getWorkOrderUsers();
                if (workOrder.getCategory().isRemovable()) {
                    TenantCategory tenantCategory = workOrder.getCategory();
                    tenantCategory.setRemovable(false);
                    tenantCategoryService.update(tenantCategory);
                }

                for (WorkOrderUser workOrderUser : workOrderUsers) {
                    workOrder.removeWorkOrderUser(workOrderUser);
                }
                workOrder.setLastModified(now);

                workOrderService.update(workOrder);
                workOrderStatisticsService.saveStatistics(user.getTenantId());
            }
        } else {
            throw new BadRequestException("User is not assigned to the work order", ErrorCodeEnum.USER_NOT_ASSIGNED_TO_WORK_ORDER.getValue());
        }
    }

    @PutMapping(value = "/work-orders/{id}/category/{categoryId}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public void updateWorkOrderCategory(Authentication auth, @PathVariable("id") Long id, @PathVariable Integer categoryId) throws EntityNotFoundException {
        User user = userService.find(auth.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());

        if (workOrder.getCategory().getId().intValue() != categoryId) {
            boolean userAssigned = false;
            for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
                if (workOrderUser.getId().getUser().getId().longValue() == user.getId().longValue()) {
                    userAssigned = true;
                    break;
                }
            }

            if (userAssigned || isTenantLead(user)) {
                if (workOrder.getStatus().equals(WorkOrderStatus.ASSIGNED) || workOrder.getStatus().equals(WorkOrderStatus.LATE)) {
                    Iterable<User> users = userService.search(categoryId, null, user.getTenantId());
                    TenantCategory category = tenantCategoryService.findById(categoryId);
                    workOrder.setCategory(category);
                    workOrder.getWorkOrderUsers().clear();

                    autoAssignTeam(workOrder, users);

                    workOrderService.update(workOrder);

                    sendPushNotifications(workOrder, tenant);
                }
            }
        }
    }

    @PutMapping(value = "/work-orders/{id}/team")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public void updateWorkOrderTeam(Principal principal, @PathVariable("id") Long id, @Valid @RequestBody UpdateWorkOrderTeamRequest updateWorkOrderTeamRequest) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());

        boolean userAssigned = false;
        for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
            if (workOrderUser.getId().getUser().getId().longValue() == user.getId().longValue()) {
                userAssigned = true;
                break;
            }
        }

        if (userAssigned || isTenantLead(user)) {
            Set<WorkOrderUser> workOrderUsers = workOrder.getWorkOrderUsers();
            List<User> newUsers = new ArrayList<>();
            List<Long> team = null;
            if (updateWorkOrderTeamRequest.getTeam() != null) {
                team = parseTeam(updateWorkOrderTeamRequest.getTeam());
            }
            if (team != null) {
                List<WorkOrderUser> toRemoveUsers = new ArrayList<>();

                for (Long userId : team) {
                    Optional<User> teamMemberOptional = userService.findByIdAndTenant(userId, user.getTenantId());
                    if (teamMemberOptional.isPresent()) {
                        boolean found = false;
                        for (WorkOrderUser workOrderUser : workOrderUsers) {
                            if (workOrderUser.getId().getUser().equals(teamMemberOptional.get()) && workOrderUser.getFinishedAt() == null) {
                                found = true;
                                break;
                            }
                        }

                        if (!found) newUsers.add(teamMemberOptional.get());
                    }
                }

                for (WorkOrderUser workOrderUser : workOrderUsers) {
                    boolean toRemove = true;
                    for (Long userId : team) {
                        if (workOrderUser.getId().getUser().getId().longValue() == userId) {
                            toRemove = false;
                            break;
                        }
                    }

                    if (toRemove) toRemoveUsers.add(workOrderUser);
                }

                for (User u : newUsers) {
                    workOrder.addWorkOrderUser(u);
                }

                for (WorkOrderUser u : toRemoveUsers) {
                    workOrder.removeWorkOrderUser(u);
                }
            }
            workOrderService.update(workOrder);
            sendPushNotifications(workOrder, newUsers, tenant);
            workOrderStatisticsService.saveStatistics(user.getTenantId());
        }
    }

    @PutMapping(value = "/work-orders/{id}/change-priority")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public void changePriority(Principal principal, @RequestBody ChangePriorityRequest request, @PathVariable Long id) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());
        boolean userAssigned = false;
        for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
            if (workOrderUser.getId().getUser().getId().longValue() == user.getId().longValue()) {
                userAssigned = true;
                break;
            }
        }

        if (userAssigned || isTenantLead(user)) {
            workOrder.setPriority(request.getPriority());
            workOrderService.update(workOrder);
        }
    }

    @GetMapping(produces = "application/json", value = "/users/search")
    @PreAuthorize("hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_LEAD')")
    public ResponseEntity<List<UserSearchResponse>> search(Authentication auth, @RequestParam Integer category, @RequestParam(required = false) String name) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());
        Iterable<User> users = userService.search(category, name, authUser.getTenantId());

        List<UserSearchResponse> response = new ArrayList<>();
        for (User user : users) {
            UserSearchResponse userSearchResponse = new UserSearchResponse();
            userSearchResponse.setId(user.getId());
            userSearchResponse.setName(user.getFirstName() + " " + user.getLastName());
            response.add(userSearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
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

    private List<Long> parseTeam(String team) {
        if (team == null || team.equalsIgnoreCase("null") || team.isBlank()) {
            return null;
        }

        return Arrays.stream(team.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }

    private void sendPushNotifications(WorkOrder workOrder, List<User> users, Tenant tenant) {
        PushNotificationService pushNotificationService = new PushNotificationService();
        for (User user : users) {
            try {
                pushNotification(workOrder, tenant, pushNotificationService, user);
            } catch (Exception e) {
                log.error("Cannot send push notifications");
            }
        }
    }

    public void removeUser(Iterable<User> users, User userToRemove) {
        Iterator<User> iterator = users.iterator();
        while (iterator.hasNext()) {
            User user = iterator.next();
            if (user.equals(userToRemove)) {
                iterator.remove();
            }
        }
    }

    private boolean isTenantLead(User user) {
        boolean isTenantLead = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_LEAD)) {
                isTenantLead = true;
                break;
            }
        }
        return isTenantLead;
    }
}
