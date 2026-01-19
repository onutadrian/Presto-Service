package ro.newtab.menteno.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.repository.UserRepository;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.BucketNotFoundException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.*;
import ro.newtab.menteno.core.common.service.impl.PushNotificationService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.repository.WorkOrderUserRepository;
import ro.newtab.menteno.core.dto.WorkOrderDTO;
import ro.newtab.menteno.core.dto.request.ChangeMultipleRequest;
import ro.newtab.menteno.core.dto.request.CreateWorkOrderRequest;
import ro.newtab.menteno.core.dto.request.UpdateWorkOrderRequest;
import ro.newtab.menteno.core.dto.response.FileDownloadResponse;
import ro.newtab.menteno.core.dto.response.WorkOrderListResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@CrossOrigin
@RequestMapping("/work-orders")
@RequiredArgsConstructor
@Log4j2
public class WorkOrderController {
    private final WorkOrderService workOrderService;
    private final WorkOrderUserRepository workOrderUserRepository;
    private final WorkOrderStatisticsService workOrderStatisticsService;
    private final UserRepository userRepository;
    private final TenantCategoryService tenantCategoryService;
    private final TenantRoomService tenantRoomService;
    private final FileStorageService fileStorageService;
    private final UserService userService;
    private final AppProperties appProperties;
    private final TranslationService translationService;
    private final TenantService tenantService;

    private List<Long> parseTeam(String team) {
        if (team == null || team.equalsIgnoreCase("null") || team.isBlank()) {
            return null;
        }

        return Arrays.stream(team.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }


    private List<Integer> parseCategories(String categories) {
        if (categories == null || categories.equalsIgnoreCase("null") || categories.isBlank()) {
            return null;
        }

        return Arrays.stream(categories.split(","))
                .map(Integer::valueOf)
                .collect(Collectors.toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<WorkOrderDTO> create(Authentication auth, @Valid @ModelAttribute CreateWorkOrderRequest createWorkOrderRequest, @RequestParam(value = "images", required = false) List<MultipartFile> images) throws EntityNotFoundException, IOException, BucketNotFoundException, BadRequestException {
        User user = userRepository.findByEmailIgnoreCase(auth.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        WorkOrder workOrder = new WorkOrder();
        workOrder.setDescription(createWorkOrderRequest.getDescription());
        workOrder.setTenantId(user.getTenantId());
        if (createWorkOrderRequest.isUrgent()) {
            workOrder.setPriority(WorkOrderPriority.URGENT);
        } else {
            workOrder.setPriority(WorkOrderPriority.NORMAL);
        }
        TenantLocationFloorRoom room = tenantRoomService.findById(createWorkOrderRequest.getRoom());
        workOrder.setRoom(room);
        workOrder.setLastModified(LocalDateTime.now());
        workOrder.setLocation(room.getTenantLocationFloor().getTenantLocation().getId());
        workOrder.setStatus(WorkOrderStatus.ASSIGNED);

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

        List<Long> team = null;
        if (createWorkOrderRequest.getTeam() != null) {
            team = parseTeam(createWorkOrderRequest.getTeam());
        }

        if (team != null) {
            for (Long userId : team) {
                Optional<User> u = userRepository.findById(userId);
                u.ifPresent(workOrder::addWorkOrderUser);
            }
        } else {
            Iterable<User> users = userService.search(tenantCategory.getId(), null, user.getTenantId());
            autoAssignTeam(workOrder, users);
        }

        if (workOrder.getWorkOrderUsers() != null && !workOrder.getWorkOrderUsers().isEmpty()) {
            WorkOrderHistory workOrderHistoryNew = new WorkOrderHistory();
            workOrderHistoryNew.setCreationDate(LocalDateTime.now());
            workOrderHistoryNew.setModifiedBy(user);
            workOrderHistoryNew.setStatus(WorkOrderStatus.NEW);
            workOrder.addHistory(workOrderHistoryNew);

            WorkOrderHistory workOrderHistoryAssigned = new WorkOrderHistory();
            workOrderHistoryAssigned.setCreationDate(LocalDateTime.now());
            workOrderHistoryAssigned.setModifiedBy(user);
            workOrderHistoryAssigned.setStatus(WorkOrderStatus.ASSIGNED);
            workOrder.addHistory(workOrderHistoryAssigned);

            sendPushNotifications(workOrder, tenant);
        } else {
            throw new BadRequestException("No available team members", ErrorCodeEnum.NO_AVAILABLE_TEAM_MEMBERS.getValue());
        }

        workOrder = workOrderService.save(workOrder);
        workOrderStatisticsService.saveStatistics(user.getTenantId());

        return new ResponseEntity<>(workOrder.toDTO(user.getLanguage(), false, true), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}/category/{categoryId}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updateWorkOrderCategory(Authentication auth, @PathVariable("id") Long id, @PathVariable Integer categoryId) throws EntityNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(auth.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());
        if (workOrder.getCategory().getId().intValue() != categoryId) {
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

    @PutMapping(value = "/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updateWorkOrder(Authentication auth, @PathVariable("id") Long id, @Valid @RequestBody UpdateWorkOrderRequest updateWorkOrderRequest) throws EntityNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(auth.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());
        boolean shouldBlockCategory = false;

        if (!workOrder.getStatus().equals(updateWorkOrderRequest.getStatus())) {
            WorkOrderHistory workOrderHistory = new WorkOrderHistory();
            workOrderHistory.setCreationDate(LocalDateTime.now());
            workOrderHistory.setModifiedBy(user);
            workOrderHistory.setStatus(updateWorkOrderRequest.getStatus());
            workOrder.setStatus(updateWorkOrderRequest.getStatus());
            workOrder.addHistory(workOrderHistory);
        }

        Set<WorkOrderUser> workOrderUsers = workOrder.getWorkOrderUsers();
        List<User> newUsers = new ArrayList<>();
        if (updateWorkOrderRequest.getStatus().equals(WorkOrderStatus.RESOLVED)) {
            if (workOrder.getCategory().isRemovable()) shouldBlockCategory = true;
            for (WorkOrderUser workOrderUser : workOrderUsers) {
                workOrder.removeWorkOrderUser(workOrderUser);
            }
        } else {
            workOrder.setPriority(updateWorkOrderRequest.getPriority());
            List<Long> team = null;
            if (updateWorkOrderRequest.getTeam() != null) {
                team = parseTeam(updateWorkOrderRequest.getTeam());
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
        }

        workOrderService.update(workOrder);

        sendPushNotifications(workOrder, newUsers, tenant);

        if (shouldBlockCategory) {
            TenantCategory tenantCategory = workOrder.getCategory();
            tenantCategory.setRemovable(false);
            tenantCategoryService.update(tenantCategory);
        }
        workOrderStatisticsService.saveStatistics(user.getTenantId());
    }

    @GetMapping(produces = "application/json", value = "/{id}")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<WorkOrderDTO> get(Authentication auth, @PathVariable long id) throws EntityNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(auth.getName());
        return new ResponseEntity<>(workOrderService.findByIdAndTenant(id, user.getTenantId()).toDTO(user.getLanguage(), false, true), HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/photos/{id}/{size}")
    public ResponseEntity<Resource> getDocument(@PathVariable("id") Long id, @PathVariable("size") String size) throws Exception {
        Optional<WorkOrderPhoto> workOrderPhotoOptional = workOrderService.findWorkOrderPhoto(id);
        if (workOrderPhotoOptional.isPresent()) {
            String bucket = appProperties.getBucket().getThumbnail();
            if (size != null && size.equals("f")) {
                bucket = appProperties.getBucket().getFull();
            }
            FileDownloadResponse resource = fileStorageService.downloadFile(workOrderPhotoOptional.get().getFileName(), bucket);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + resource.getFileName())
                    .contentType(resource.getContentType())
                    .contentLength(resource.getContentLength())
                    .body(resource.getContent());
        }

        return null;
    }

    @GetMapping(produces = "application/json")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<Map<String, Object>> list(Principal principal, @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String description, @RequestParam(required = false) WorkOrderStatus status, @RequestParam(required = false) WorkOrderPriority priority, @RequestParam(required = false) String category, @RequestParam(required = false) String team) {
        User user = userService.find(principal.getName());
        UserTenantLocation userTenantLocation = null;
        boolean isAdmin = false;
        for (Role role : user.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        List<Integer> categories = parseCategories(category);
        if (!isAdmin) {
            userTenantLocation = user.findSelectedLocationById();
            if (categories == null) {
                categories = new ArrayList<>();
                categories.add(userTenantLocation.getCategory().getId());
            }
        }
        List<Long> users = parseTeam(team);

        Sort sort = Sort.by("lastModified").descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<WorkOrder> workOrders = workOrderService.getAll(user.getTenantId(), description, status, priority, user.getSelectedLocation(), users, categories, pageable);

        List<WorkOrderListResponse> workOrderListResponses = new ArrayList<>();
        for (WorkOrder workOrder : workOrders) {
            workOrderListResponses.add(workOrder.toListResponse(user.getLanguage(), false));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("results", workOrderListResponses);
        response.put("currentPage", workOrders.getNumber());
        response.put("totalItems", workOrders.getTotalElements());
        response.put("totalPages", workOrders.getTotalPages());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void delete(Authentication auth, @PathVariable("id") Long id) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        WorkOrder workOrder = workOrderService.findByIdAndTenant(id, userDetails.getTenantId());
        if (!workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
            workOrderService.delete(workOrder);
        }
        workOrderStatisticsService.saveStatistics(userDetails.getTenantId());
    }

    @PutMapping(value = "/delete")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void deleteMultiple(Authentication auth, @RequestBody ChangeMultipleRequest request) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        List<WorkOrder> workOrdersToDelete = new ArrayList<>();
        for (Long id : request.getWorkOrders()) {
            WorkOrder workOrder = workOrderService.findByIdAndTenant(id, userDetails.getTenantId());
            if (!workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                workOrdersToDelete.add(workOrder);
            }
        }
        workOrderService.deleteAll(workOrdersToDelete);
        workOrderStatisticsService.saveStatistics(userDetails.getTenantId());
    }

    @PutMapping(value = "/mark-resolved")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void markResolved(Principal principal, @RequestBody ChangeMultipleRequest request) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        for (Long id : request.getWorkOrders()) {
            WorkOrder workOrder = workOrderService.findByIdAndTenant(id, user.getTenantId());
            if (!workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                WorkOrderHistory workOrderHistory = new WorkOrderHistory();
                workOrderHistory.setCreationDate(LocalDateTime.now());
                workOrderHistory.setModifiedBy(user);
                workOrderHistory.setStatus(WorkOrderStatus.RESOLVED);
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
            }
        }
    }

    @PutMapping(value = "/change-priority")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void changePriority(Authentication auth, @RequestBody ChangeMultipleRequest request) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        List<WorkOrder> workOrdersToUpdate = new ArrayList<>();
        for (Long id : request.getWorkOrders()) {
            WorkOrder workOrder = workOrderService.findByIdAndTenant(id, userDetails.getTenantId());
            if (!workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                workOrder.setPriority(request.getPriority());
                workOrdersToUpdate.add(workOrder);
            }
        }

        workOrderService.updateAll(workOrdersToUpdate);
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

    private void pushNotification(WorkOrder workOrder, Tenant tenant, PushNotificationService pushNotificationService, User user) throws Exception {
        if (user.getPushNotificationToken() != null) {
            String response = pushNotificationService.sendNotification(translationService.translate("notification.title",
                    new String[]{}, user.getLanguage() != null ? user.getLanguage() : tenant.getDefaultLanguage()), translationService.translate("notification.body",
                    new String[]{workOrder.getDescription()}, user.getLanguage() != null ? user.getLanguage() : tenant.getDefaultLanguage()), user.getPushNotificationToken());
            log.info("Sent push notification message: " + response);
        }
    }
}
