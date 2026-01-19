package ro.newtab.menteno.core.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;
import ro.newtab.menteno.core.authentication.dto.UserDTO;
import ro.newtab.menteno.core.authentication.exception.UserNotFoundException;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.repository.RoleRepository;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.*;
import ro.newtab.menteno.core.common.service.*;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.common.utilities.EmailUtil;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.common.utilities.ImageUtils;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.dto.OnboardingUserLocation;
import ro.newtab.menteno.core.dto.UpdateUserDTO;
import ro.newtab.menteno.core.dto.UserUnavailabilityDTO;
import ro.newtab.menteno.core.dto.request.*;
import ro.newtab.menteno.core.dto.response.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.springframework.web.bind.annotation.RequestMethod.PUT;

@RestController
@CrossOrigin
@RequestMapping("/users")
@RequiredArgsConstructor
@Log4j2
public class UserController {

    private final UserService userService;
    private final TenantService tenantService;
    private final AppProperties appProperties;
    private final EmailService emailService;
    private final FreeMarkerConfigurer freeMarkerConfigurer;
    private final TenantLocationService tenantLocationService;
    private final TenantCategoryService tenantCategoryService;
    private final WorkOrderService workOrderService;
    private final UserUnavailabilityService userUnavailabilityService;
    private final TranslationService translationService;
    private final RoleRepository roleRepository;

    @Value("${profilePhotoUploadDir}")
    private String profilePhotoUploadDir;

    @GetMapping(value = "/profile")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_SUPER_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<UserDTO> getData(Principal principal) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        UserDTO userDTO = user.toDTO();
        userDTO.setOnboardingCompleted(tenant.isOnboardingComplete());

        if (userDTO.getSelectedLocation() != null) {
            TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(userDTO.getSelectedLocation(), tenant);
            if (tenantLocation.getLogoImageContent() != null) {
                LocationImageResponse locationImageResponse = new LocationImageResponse();
                locationImageResponse.setLogoImageName(UUID.randomUUID().toString());
                locationImageResponse.setLogoImageType(tenantLocation.getLogoImageType());
                locationImageResponse.setLogoImageContent(ImageLib.decompressBytes(tenantLocation.getLogoImageContent()));

                userDTO.setSelectedLocationImage(locationImageResponse);
            }
        }

        return new ResponseEntity<>(userDTO, HttpStatus.OK);
    }

    @PutMapping(value = "/profile")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_SUPER_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updateProfile(Principal principal, @Valid @RequestBody UpdateUserProfileRequest request) {
        User user = userService.find(principal.getName());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setLanguage(request.getLanguage());

        userService.update(user);
    }

    @RequestMapping(method = PUT, value = "/profile/photo", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_SUPER_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updateProfilePhoto(Principal principal, @RequestParam(value = "image") MultipartFile image) throws BadRequestException {
        User user = userService.find(principal.getName());

        if (image.isEmpty()) {
            throw new BadRequestException("Please select a file to upload.", ErrorCodeEnum.MISSING_FILE_FOR_UPLOAD.getValue());
        }

        try {
            String filename = UUID.randomUUID() + "-" + image.getOriginalFilename();
            log.info("Upload file name: {}", filename);
            Path destinationFile = Paths.get(profilePhotoUploadDir).resolve(
                            Paths.get(filename))
                    .normalize().toAbsolutePath();

            log.info("Upload file path");
            log.info(destinationFile);
            if (!destinationFile.getParent().equals(Paths.get(profilePhotoUploadDir).toAbsolutePath())) {
                throw new InvalidLocationForUploadException("Cannot store file outside current directory.");
            }

            byte[] processedImage = ImageUtils.resizeAndCompressImage(image.getBytes(), appProperties.getSettings().getMaxProfileImageSize());
            Files.write(destinationFile, processedImage);

            user.setProfileImage(filename);
            userService.update(user);
        } catch (Exception e) {
            throw new BadRequestException(e.getMessage(), ErrorCodeEnum.ERROR_UPLOADING_FILE.getValue());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> add(Authentication auth, @Valid @RequestBody OnboardingUserRequest userRequest, final HttpServletRequest request) throws EntityNotFoundException, BadRequestException {
        UserDTO user = new UserDTO();

        UserDetailsImpl userData = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userData.getTenantId());
        user.setTenantId(userData.getTenantId());

        List<ERole> roles = new ArrayList<>();
        roles.add(userRequest.getRole());

        user.setRoles(roles);
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        user.setLanguage(tenant.getDefaultLanguage());

        final User registered = userService.registerNewAccount(user);

        for (OnboardingUserLocation onboardingUserLocation : userRequest.getLocations()) {
            UserTenantLocation userTenantLocation = new UserTenantLocation();
            userTenantLocation.setLocation(tenantLocationService.findById(onboardingUserLocation.getLocationId()));
            userTenantLocation.setCategory(tenantCategoryService.findByIdAndLocation(onboardingUserLocation.getLocationId(), onboardingUserLocation.getCategoryId()).getId().getTenantCategory());

            registered.addUserTenantLocation(userTenantLocation);
        }
        if (registered.getLocations().stream().findFirst().isPresent()) {
            registered.setSelectedLocation(registered.getLocations().stream().findFirst().get().getLocation().getId());
        } else {
            registered.setSelectedLocation(tenant.getLocations().get(0).getId());
        }
        userService.update(registered);

        final String token = UUID.randomUUID().toString();

        userService.createVerificationTokenFor(registered, token);

        final String confirmationUrl = request.getScheme() + "://" + appProperties.getWebAppURL() + "/confirmation?token=" + token;

        Map<String, Object> model = new HashMap<>();
        model.put("firstName", registered.getFirstName());
        model.put("email", registered.getEmail());
        model.put("confirmationUrl", confirmationUrl);

        String lang = userRequest.getLanguage() != null ? userRequest.getLanguage() : tenant.getDefaultLanguage();
        emailService.sendEmail(user.getEmail(), translationService.translate("email.new-account.subject",
                null, lang), EmailUtil.geContentFromTemplate(freeMarkerConfigurer, model, "new-account-email.ftl", lang), lang);
        return ResponseEntity.ok(registered.toDTO());
    }

    @GetMapping(produces = "application/json")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<Map<String, Object>> list(Authentication auth, @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String name) {

        UserDetailsImpl userData = (UserDetailsImpl) auth.getPrincipal();
        User loggedInUser = userService.find(userData.getUsername());

        Sort sort = Sort.by("firstName").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> users = userService.getAllInLocation(userData.getTenantId(), loggedInUser.getSelectedLocation(), name, pageable);

        List<UserListResponse> userList = new ArrayList<>();
        for (User u : users) {
            UserListResponse user = new UserListResponse();
            user.setId(u.getId());
            user.setName(u.getFirstName() + " " + u.getLastName());
            if (u.getRoles().stream().findFirst().isPresent()) {
                user.setRole(u.getRoles().stream().findFirst().get().getName());
            }
            user.setStatus(userService.getStatus(u));
            user.setProfileImage(u.getProfileImage());
            user.setPhone(u.getPhone());
            user.setEmail(u.getEmail());

            int waiting = 0;
            int urgent = 0;
            int normal = 0;
            List<WorkOrder> workOrders = workOrderService.findWorkOrderForUserInLocation(u.getId(), loggedInUser.getSelectedLocation());
            for (WorkOrder workOrder : workOrders) {
                if (workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                    if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                        normal++;
                    } else {
                        urgent++;
                    }
                } else if (workOrder.getStatus().equals(WorkOrderStatus.ASSIGNED) || workOrder.getStatus().equals(WorkOrderStatus.LATE)) {
                    waiting++;
                }
            }
            user.setWaiting(waiting);
            user.setUrgent(urgent);
            user.setNormal(normal);

            userList.add(user);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("results", userList);
        response.put("currentPage", users.getNumber());
        response.put("totalItems", users.getTotalElements());
        response.put("totalPages", users.getTotalPages());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping(produces = "application/json", value = "/{id}")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<UpdateUserDTO> read(Authentication auth, @PathVariable Long id) throws UserNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            UpdateUserDTO response = new UpdateUserDTO();
            response.setId(user.getId());
            if (user.getRoles().stream().findFirst().isPresent()) {
                response.setRole(user.getRoles().stream().findFirst().get().getName());
            }
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setEmail(user.getEmail());
            List<OnboardingUserLocation> locations = new ArrayList<>();
            for (UserTenantLocation userTenantLocation : user.getLocations()) {
                OnboardingUserLocation onboardingUserLocation = new OnboardingUserLocation();
                onboardingUserLocation.setLocationId(userTenantLocation.getLocation().getId());
                if (userTenantLocation.getCategory() != null) {
                    onboardingUserLocation.setCategoryId(userTenantLocation.getCategory().getId());
                }
                onboardingUserLocation.setId(userTenantLocation.getId());

                locations.add(onboardingUserLocation);
            }
            response.setLocations(locations);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } else throw new UserNotFoundException("User not found");
    }

    @GetMapping(produces = "application/json", value = "/{id}/work-orders")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<UserWorkOrdersResponse> readWorkOrders(Authentication auth, @PathVariable Long id) throws UserNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            UserWorkOrdersResponse response = new UserWorkOrdersResponse();
            response.setId(user.getId());
            if (user.getRoles().stream().findFirst().isPresent()) {
                response.setRole(user.getRoles().stream().findFirst().get().getName());
            }
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setPhone(user.getPhone());
            response.setStatus(userService.getStatus(user));
            response.setProfileImage(user.getProfileImageContent());
            response.setProfileImageType(user.getProfileImageType());

            List<WorkOrder> workOrders = workOrderService.findWorkOrderForUserInLocation(user.getId(), user.getSelectedLocation());
            int resolved = 0;
            int assigned = 0;
            int numberOfWorkOrders = 0;
            int numberOfResolvedNormalWorkOrders = 0;
            int numberOfResolvedUrgentWorkOrders = 0;
            long minutesToStartWork = 0;
            long minutesToSolveUrgent = 0;
            long minutesToSolveNormal = 0;
            for (WorkOrder workOrder : workOrders) {
                if (workOrder.getStatus().equals(WorkOrderStatus.ASSIGNED) || workOrder.getStatus().equals(WorkOrderStatus.LATE)) {
                    assigned++;
                } else if (workOrder.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                    resolved++;
                }

                for (WorkOrderUser workOrderUser : workOrder.getWorkOrderUsers()) {
                    if (user.getId().longValue() == workOrderUser.getId().getUser().getId().longValue()) {
                        if (workOrderUser.getAssignedAt() != null && workOrderUser.getStartedAt() != null) {
                            numberOfWorkOrders++;
                            minutesToStartWork += calculateMinutesDifference(workOrderUser.getAssignedAt(), workOrderUser.getStartedAt());
                        }

                        if (workOrderUser.getStartedAt() != null && workOrderUser.getFinishedAt() != null) {
                            if (workOrder.getPriority().equals(WorkOrderPriority.NORMAL)) {
                                minutesToSolveNormal += calculateMinutesDifference(workOrderUser.getStartedAt(), workOrderUser.getFinishedAt());
                                numberOfResolvedNormalWorkOrders++;
                            } else {
                                minutesToSolveUrgent += calculateMinutesDifference(workOrderUser.getStartedAt(), workOrderUser.getFinishedAt());
                                numberOfResolvedUrgentWorkOrders++;
                            }
                        }
                    }
                }
            }

            response.setTimeToStartWork(calculateTime(minutesToStartWork, numberOfWorkOrders));
            response.setTimeToResolveNormal(calculateTime(minutesToSolveNormal, numberOfResolvedNormalWorkOrders));
            response.setTimeToResolveUrgent(calculateTime(minutesToSolveUrgent, numberOfResolvedUrgentWorkOrders));
            response.setAssigned(assigned);
            response.setResolved(resolved);

            List<WorkOrderHistory> workOrderHistories = workOrderService.findLatestWorkForUser(user.getTenantId(), user.getId());
            List<ActivitySummaryResponse> activities = new ArrayList<>();
            for (WorkOrderHistory workOrderHistory : workOrderHistories) {
                ActivitySummaryResponse activitySummaryResponse = new ActivitySummaryResponse();
                activitySummaryResponse.setDate(workOrderHistory.getCreationDate().toString());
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
            }
            response.setActivities(activities);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else throw new UserNotFoundException("User not found");
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void update(Authentication auth, @Valid @RequestBody UpdateUserDTO request, @PathVariable("id") Long id) throws EntityNotFoundException, UserNotFoundException, OnboardingCompletedException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (!user.getEmail().equalsIgnoreCase(request.getEmail()) && userService.emailExists(request.getEmail())) {
                throw new BadRequestException("An account with this email address is already registered", ErrorCodeEnum.USER_ALREADY_EXISTS.getValue());
            }
            user.setEmail(request.getEmail());
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());

            boolean found = false;
            for (Role role : user.getRoles()) {
                if (role.getName().equals(request.getRole())) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                user.getRoles().clear();
                Optional<Role> role = roleRepository.findByName(request.getRole());
                role.ifPresent(value -> user.getRoles().add(value));
            }

            List<UserTenantLocation> newUserTenantLocation = new ArrayList<>();
            for (OnboardingUserLocation requestItem : request.getLocations()) {
                if (requestItem.getId() == null) {
                    UserTenantLocation userTenantLocation = new UserTenantLocation();
                    userTenantLocation.setLocation(tenantLocationService.findById(requestItem.getLocationId()));
                    userTenantLocation.setCategory(tenantCategoryService.findByIdAndLocation(requestItem.getLocationId(), requestItem.getCategoryId()).getId().getTenantCategory());

                    newUserTenantLocation.add(userTenantLocation);
                } else {
                    for (UserTenantLocation userTenantLocation : user.getLocations()) {
                        if (requestItem.getId().longValue() == userTenantLocation.getId()) {
                            if (requestItem.getLocationId() != null) {
                                userTenantLocation.setLocation(tenantLocationService.findById(requestItem.getLocationId()));
                            }
                            if (requestItem.getCategoryId() != null) {
                                userTenantLocation.setCategory(tenantCategoryService.findByIdAndLocation(requestItem.getLocationId(), requestItem.getCategoryId()).getId().getTenantCategory());
                            }
                            break;
                        }
                    }
                }
            }

            List<UserTenantLocation> userTenantLocationsToRemove = new ArrayList<>();
            for (UserTenantLocation userTenantLocation : user.getLocations()) {
                boolean foundItem = false;
                for (OnboardingUserLocation requestItem : request.getLocations()) {
                    if (requestItem.getId() != null && requestItem.getId().intValue() == userTenantLocation.getId()) {
                        foundItem = true;
                        break;
                    }
                }

                if (!foundItem) {
                    userTenantLocationsToRemove.add(userTenantLocation);
                }
            }

            for (UserTenantLocation rwl : newUserTenantLocation) {
                user.addUserTenantLocation(rwl);
            }
            for (UserTenantLocation rwl : userTenantLocationsToRemove) {
                user.removeTenantLocation(rwl);
            }

            if (user.getLocations().stream().findFirst().isPresent()) {
                user.setSelectedLocation(user.getLocations().stream().findFirst().get().getLocation().getId());
            }
            userService.update(user);

            //TODO if email was changed disable account and reactivate
        } else {
            throw new UserNotFoundException("User not found");
        }
    }

    @PutMapping(value = "/{id}/locations/select")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') or hasRole('ROLE_TENANT_USER') or hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updateSelectedLocation(Authentication auth, @Valid @RequestBody UserSelectedLocationRequest userSelectedLocationRequest, @PathVariable("id") Long id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setSelectedLocation(userSelectedLocationRequest.getLocationId());

            userService.update(user);
        }
    }

    @PutMapping(value = "/{id}/push-token")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN') or hasRole('ROLE_TENANT_ADMIN') or hasRole('ROLE_TENANT_USER') or hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void updatePushNotificationToken(Authentication auth, @Valid @RequestBody PushNotificationUpdateRequest pushNotificationUpdateRequest, @PathVariable("id") Long id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPushNotificationToken(pushNotificationUpdateRequest.getToken());
            userService.update(user);
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeUser(Authentication auth, @PathVariable long id) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> user = userService.findByIdAndTenant(id, userDetails.getTenantId());
        user.ifPresent(userService::softDelete);
    }

    @DeleteMapping(value = "/delete")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeUsers(Authentication auth, @Valid @RequestBody DeleteUserRequest deleteUserRequest) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        for (Long l : deleteUserRequest.getUsers()) {
            Optional<User> user = userService.findByIdAndTenant(l, userDetails.getTenantId());
            user.ifPresent(userService::softDelete);
        }
    }

    @GetMapping(produces = "application/json", value = "/search")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<UserSearchResponse>> search(Authentication auth, @RequestParam(required = false) Integer category, @RequestParam(required = false) String name) {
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

    @GetMapping(produces = "application/json", value = "/filter")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<UserSearchResponse>> filter(Authentication auth, @RequestParam List<Integer> categories, @RequestParam(required = false) String name) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());
        Iterable<User> users = userService.filter(categories, name, authUser.getTenantId());

        List<UserSearchResponse> response = new ArrayList<>();
        for (User user : users) {
            UserSearchResponse userSearchResponse = new UserSearchResponse();
            userSearchResponse.setId(user.getId());
            userSearchResponse.setName(user.getFirstName() + " " + user.getLastName());
            response.add(userSearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping(produces = "application/json", value = "/search/details")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<TeamMemberStatusResponse>> searchWithDetails(Authentication auth, @RequestParam(required = false) Integer category, @RequestParam(required = false) String name) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());
        Iterable<User> users = userService.search(category, name, authUser.getTenantId());

        List<TeamMemberStatusResponse> response = new ArrayList<>();
        for (User user : users) {
            TeamMemberStatusResponse userSearchResponse = new TeamMemberStatusResponse();
            userSearchResponse.setId(user.getId());
            userSearchResponse.setName(user.getFirstName() + " " + user.getLastName());
            userSearchResponse.setProfileImage(user.getProfileImage());
            userSearchResponse.setStatus(userService.getStatus(user));
            if (!userSearchResponse.getStatus().equals(TeamMemberStatus.INACTIVE)) {
                response.add(userSearchResponse);
            }
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/{id}/unavailabilities")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<UserUnavailabilityDTO>> listUnavailabilities(Authentication auth, @PathVariable Long id) throws UserNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            List<UserUnavailabilityDTO> response = new ArrayList<>();
            for (UserUnavailability uu : userOptional.get().getUnavailabilities()) {
                response.add(uu.toDTO());
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            throw new UserNotFoundException("User not found");
        }
    }

    @DeleteMapping(produces = "application/json", value = "/{id}/unavailabilities/{uid}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public void deleteUnavailability(Authentication auth, @PathVariable Long id, @PathVariable Long uid) throws EntityNotFoundException {
        Optional<UserUnavailability> unavailabilityOptional = userUnavailabilityService.findByIdAndUserId(uid, id);
        if (unavailabilityOptional.isPresent()) {
            userUnavailabilityService.delete(unavailabilityOptional.get());
        } else {
            throw new EntityNotFoundException("Unavailability period not found");
        }
    }

    @PostMapping(value = "/{id}/unavailabilities")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<?> addUnavailability(Authentication auth, @Valid @RequestBody UserUnavailabilityRequest request, @PathVariable Long id) throws UserNotFoundException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            LocalDate startDate = LocalDate.parse(request.getStartDate(), DateTimeFormatter.ISO_DATE);
            LocalDate endDate = LocalDate.parse(request.getEndDate(), DateTimeFormatter.ISO_DATE);
            UserUnavailability newUnavailability = new UserUnavailability();
            newUnavailability.setUser(user);
            newUnavailability.setStartDate(startDate);
            newUnavailability.setEndDate(endDate);

            if (!hasOverlap(user.getUnavailabilities(), newUnavailability)) {
                user.getUnavailabilities().add(newUnavailability);
                userService.update(user);
            } else {
                throw new BadRequestException("Overlapping unavailability period", ErrorCodeEnum.OVERLAPPING_UNAVAILABILITY.getValue());
            }

            return new ResponseEntity<>(newUnavailability.toDTO(), HttpStatus.OK);
        } else {
            throw new UserNotFoundException("User not found");
        }
    }

    private boolean hasOverlap(List<UserUnavailability> existingList, UserUnavailability newUnavailability) {
        for (UserUnavailability existing : existingList) {
            if (overlapExists(existing, newUnavailability)) {
                return true;
            }
        }
        return false;
    }

    private boolean overlapExists(UserUnavailability existing, UserUnavailability newUnavailability) {
        return (newUnavailability.getStartDate().isBefore(existing.getEndDate()) ||
                newUnavailability.getStartDate().isEqual(existing.getEndDate())) &&
                (newUnavailability.getEndDate().isAfter(existing.getStartDate()) ||
                        newUnavailability.getEndDate().isEqual(existing.getStartDate()));
    }

    private long calculateMinutesDifference(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        Duration duration = Duration.between(dateTime1, dateTime2);
        return duration.toMinutes();
    }

    private String calculateTime(long minutesToStartWork, int numberOfWorkOrders) {
        if (numberOfWorkOrders == 0) {
            return "N/A";
        }

        long averageDuration = minutesToStartWork / numberOfWorkOrders;
        double hours = (double) averageDuration / 60;

        if (hours >= 1) {
            return String.format("%.1fh", hours);
        } else {
            return String.format("%dm", averageDuration);
        }
    }
}
