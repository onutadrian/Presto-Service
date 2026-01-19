package ro.newtab.menteno.core.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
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
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.exception.OnboardingCompletedException;
import ro.newtab.menteno.core.common.service.EmailService;
import ro.newtab.menteno.core.common.service.TenantCategoryService;
import ro.newtab.menteno.core.common.service.TenantLocationService;
import ro.newtab.menteno.core.common.service.TenantService;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.common.utilities.EmailUtil;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.dto.FloorsSetupDTO;
import ro.newtab.menteno.core.dto.OnboardingUserLocation;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.TenantDTO;
import ro.newtab.menteno.core.dto.request.OnboardingUserRequest;
import ro.newtab.menteno.core.dto.request.SaveLocationRequest;
import ro.newtab.menteno.core.dto.request.SaveTenantCategoryRequest;
import ro.newtab.menteno.core.dto.response.LocationImageResponse;
import ro.newtab.menteno.core.dto.response.OnboardingUserResponse;

import java.io.IOException;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.springframework.web.bind.annotation.RequestMethod.PUT;

@RestController
@CrossOrigin
@RequestMapping("/onboarding")
@RequiredArgsConstructor
@Log4j2
public class OnboardingController {
    private final TranslationService translationService;
    private final TenantService tenantService;
    private final TenantLocationService tenantLocationService;
    private final TenantCategoryService tenantCategoryService;
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final AppProperties appProperties;
    private final EmailService emailService;
    private final FreeMarkerConfigurer freeMarkerConfigurer;

    @GetMapping(produces = "application/json", value = "/locations")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<TenantDTO> get(Principal principal) throws EntityNotFoundException, OnboardingCompletedException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        return new ResponseEntity<>(tenant.toDTO(user.getLanguage(), true, true, true, false, true, false), HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/categories")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<List<TenantCategoryDTO>> getDefaultCategories(Principal principal) throws EntityNotFoundException, OnboardingCompletedException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        List<TenantCategoryDTO> response = new ArrayList<>();
        for (TenantCategory tenantCategory : tenant.getCategories()) {
            response.add(tenantCategory.toDTO(user.getLanguage()));
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/categories")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> addTenantCategories(Principal principal, @Valid @RequestBody List<SaveTenantCategoryRequest> categories) throws EntityNotFoundException, OnboardingCompletedException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        List<TenantCategory> tenantCategories = new ArrayList<>();
        for (SaveTenantCategoryRequest request : categories) {
            TenantCategory tenantCategory = new TenantCategory();
            tenantCategory.setTenant(tenant);

            Set<TenantCategoryTranslation> translations = new HashSet<>();
            TenantCategoryTranslation englishTranslation = new TenantCategoryTranslation();
            englishTranslation.setTenantCategory(tenantCategory);
            englishTranslation.setLanguage("en");
            englishTranslation.setName(request.getName());
            translations.add(englishTranslation);

            TenantCategoryTranslation romanianTranslation = new TenantCategoryTranslation();
            romanianTranslation.setTenantCategory(tenantCategory);
            romanianTranslation.setLanguage("ro");
            romanianTranslation.setName(request.getName());
            translations.add(romanianTranslation);

            tenantCategory.setTranslations(translations);

            tenantCategory.setRemovable(true);

            tenantCategories.add(tenantCategory);
        }

        Iterable<TenantCategory> saveTenantCategoryResponse = tenantCategoryService.saveAll(tenantCategories);

        List<TenantCategoryDTO> response = new ArrayList<>();
        for (TenantCategory tenantCategory : saveTenantCategoryResponse) {
            response.add(tenantCategory.toDTO(user.getLanguage()));
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping(value = "/categories/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeCategory(Authentication auth, @PathVariable("id") Integer id) throws EntityNotFoundException, OnboardingCompletedException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }
        TenantCategory tenantCategory = tenantCategoryService.findByIdAndTenant(id, userDetails.getTenantId());
        boolean inUse = checkCategoryUsage(tenant, tenantCategory.getId());
        if (tenantCategory.isRemovable() && !inUse) {
            tenantCategoryService.delete(tenantCategory);
        } else {
            throw new BadRequestException("Cannot deselect/remove category. Category is in use", ErrorCodeEnum.CATEGORY_IN_USE.getValue());
        }
    }

    @RequestMapping(method = PUT, value = "/locations/{id}/photo", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<LocationImageResponse> updateLocationPhoto(Authentication auth, @PathVariable("id") UUID id, @RequestParam(value = "image") MultipartFile image) throws IOException, EntityNotFoundException, OnboardingCompletedException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }
        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(id, tenant);

        LocationImageResponse response = new LocationImageResponse();
        if (image != null) {
            tenantLocation.setLogoImageType(image.getContentType());
            tenantLocation.setLogoImageContent(ImageLib.compressBytes(image.getBytes()));

            response.setLogoImageName(UUID.randomUUID().toString());
            response.setLogoImageType(image.getContentType());
            response.setLogoImageContent(image.getBytes());
        }

        tenantLocationService.update(tenantLocation);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping(value = "/locations/{id}/photo")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeLocationPhoto(Authentication auth, @PathVariable("id") UUID id) throws EntityNotFoundException, OnboardingCompletedException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Tenant tenant = tenantService.findById(userDetails.getTenantId());
        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }
        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(id, tenant);

        tenantLocation.setLogoImageType(null);
        tenantLocation.setLogoImageContent(null);

        tenantLocationService.update(tenantLocation);
    }

    @PutMapping(value = "/locations/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void updateLocation(Authentication auth, @PathVariable("id") UUID id, @Valid @RequestBody SaveLocationRequest saveLocationRequest) throws EntityNotFoundException, IOException, OnboardingCompletedException {

        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(id, tenant);
        tenantLocation.setName(saveLocationRequest.getName());

        Set<Integer> dtoCategoryIds = saveLocationRequest.getCategories().stream()
                .map(TenantCategoryDTO::getId)
                .collect(Collectors.toSet());

        Iterable<TenantCategory> requestedCategoriesIterable = tenantCategoryService.findAllById(dtoCategoryIds);
        List<TenantCategory> requestedCategories = StreamSupport.stream(requestedCategoriesIterable.spliterator(), false).toList();

        Set<Integer> currentCategoryIds = tenantLocation.getCategories().stream()
                .map(TenantCategory::getId)
                .collect(Collectors.toSet());

        tenantLocation.getCategories().removeIf(category -> !dtoCategoryIds.contains(category.getId()));
        requestedCategories.stream()
                .filter(category -> !currentCategoryIds.contains(category.getId()))
                .forEach(tenantLocation.getCategories()::add);

        if (saveLocationRequest.getFloorsSetup() != null) {
            final ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(saveLocationRequest.getFloorsSetup());
            tenantLocation.setFloorsSetup(json);
        }

        tenantLocationService.update(tenantLocation);
    }

    @GetMapping(produces = "application/json", value = "/users")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<List<OnboardingUserResponse>> list(Authentication auth) throws EntityNotFoundException, OnboardingCompletedException, BadRequestException {

        UserDetailsImpl userData = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userData.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        Iterable<User> users = userService.getAllByTenantAndRole(userData.getTenantId());

        List<OnboardingUserResponse> userList = new ArrayList<>();
        for (User u : users) {
            OnboardingUserResponse onboardingUserResponse = new OnboardingUserResponse();
            onboardingUserResponse.setId(u.getId());
            onboardingUserResponse.setFirstName(u.getFirstName());
            onboardingUserResponse.setLastName(u.getLastName());
            onboardingUserResponse.setEmail(u.getEmail());
            if (u.getRoles().stream().findFirst().isPresent()) {
                onboardingUserResponse.setRole(u.getRoles().stream().findFirst().get().getName());
            } else {
                throw new BadRequestException("User has no role defined", ErrorCodeEnum.NO_DEFINED_ROLE_FOR_USER.getValue());
            }

            List<OnboardingUserLocation> locations = new ArrayList<>();
            for (UserTenantLocation userTenantLocation : u.getLocations()) {
                OnboardingUserLocation onboardingUserLocation = new OnboardingUserLocation();
                onboardingUserLocation.setLocationId(userTenantLocation.getLocation().getId());
                if (userTenantLocation.getCategory() != null) {
                    onboardingUserLocation.setCategoryId(userTenantLocation.getCategory().getId());
                }
                onboardingUserLocation.setId(userTenantLocation.getId());

                locations.add(onboardingUserLocation);
            }
            onboardingUserResponse.setLocations(locations);

            userList.add(onboardingUserResponse);
        }

        return new ResponseEntity<>(userList, HttpStatus.OK);
    }

    @PostMapping(value = "/users")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> addUser(Authentication auth, @Valid @RequestBody OnboardingUserRequest userRequest) throws EntityNotFoundException, OnboardingCompletedException, BadRequestException {
        UserDTO user = new UserDTO();

        UserDetailsImpl userData = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userData.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        user.setTenantId(userData.getTenantId());

        List<ERole> roles = new ArrayList<>();
        roles.add(userRequest.getRole());

        user.setRoles(roles);
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        user.setLanguage(userRequest.getLanguage() != null ? userRequest.getLanguage() : tenant.getDefaultLanguage());

        final User registered = userService.registerNewAccount(user);

        for (OnboardingUserLocation onboardingUserLocation : userRequest.getLocations()) {
            UserTenantLocation userTenantLocation = new UserTenantLocation();
            userTenantLocation.setLocation(tenantLocationService.findById(onboardingUserLocation.getLocationId()));
            if (onboardingUserLocation.getCategoryId() != null) {
                userTenantLocation.setCategory(tenantCategoryService.findByIdAndLocation(onboardingUserLocation.getLocationId(), onboardingUserLocation.getCategoryId()).getId().getTenantCategory());
            }

            registered.addUserTenantLocation(userTenantLocation);
        }
        if (registered.getLocations().stream().findFirst().isPresent()) {
            registered.setSelectedLocation(registered.getLocations().stream().findFirst().get().getLocation().getId());
        }
        userService.update(registered);

        return ResponseEntity.ok(registered.toDTO());
    }

    @PutMapping(value = "/users/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void updateUser(Authentication auth, @Valid @RequestBody OnboardingUserRequest onboardingUserRequest, @PathVariable("id") Long id) throws EntityNotFoundException, UserNotFoundException, OnboardingCompletedException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }
        Optional<User> userOptional = userService.findByIdAndTenant(id, userDetails.getTenantId());
        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (!user.getEmail().equalsIgnoreCase(onboardingUserRequest.getEmail()) && userService.emailExists(onboardingUserRequest.getEmail())) {
                throw new BadRequestException("An account with this email address is already registered", ErrorCodeEnum.USER_ALREADY_EXISTS.getValue());
            }

            user.setEmail(onboardingUserRequest.getEmail());
            user.setFirstName(onboardingUserRequest.getFirstName());
            user.setLastName(onboardingUserRequest.getLastName());

            boolean found = false;
            for (Role role : user.getRoles()) {
                if (role.getName().equals(onboardingUserRequest.getRole())) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                user.getRoles().clear();
                Optional<Role> role = roleRepository.findByName(onboardingUserRequest.getRole());
                role.ifPresent(value -> user.getRoles().add(value));
            }

            List<UserTenantLocation> newUserTenantLocation = new ArrayList<>();
            for (OnboardingUserLocation requestItem : onboardingUserRequest.getLocations()) {
                if (requestItem.getId() == null) {
                    UserTenantLocation userTenantLocation = new UserTenantLocation();
                    userTenantLocation.setLocation(tenantLocationService.findById(requestItem.getLocationId()));
                    if (requestItem.getCategoryId() != null) {
                        userTenantLocation.setCategory(tenantCategoryService.findByIdAndLocation(requestItem.getLocationId(), requestItem.getCategoryId()).getId().getTenantCategory());
                    }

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
                for (OnboardingUserLocation requestItem : onboardingUserRequest.getLocations()) {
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
        } else {
            throw new UserNotFoundException("User not found");
        }
    }

    @DeleteMapping(value = "/users/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeUser(Authentication auth, @PathVariable("id") Long id) throws OnboardingCompletedException, EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }
        Optional<User> user = userService.findByIdAndTenant(id, userDetails.getTenantId());
        user.ifPresent(userService::delete);
    }

    @PostMapping(value = "/finish")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> finishOnboarding(Authentication auth, final HttpServletRequest request) throws EntityNotFoundException, OnboardingCompletedException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        if (tenant.isOnboardingComplete()) {
            throw new OnboardingCompletedException("Onboarding is already completed");
        }

        final ObjectMapper objectMapper = new ObjectMapper();
        if (tenant.getLocations() != null) {
            List<TenantLocation> locationsToUpdate = new ArrayList<>();
            int totalNumberOfRoomsRequested = 0;
            for (TenantLocation tenantLocation : tenant.getLocations()) {
                if (tenantLocation.getFloorsSetup() != null) {
                    try {
                        List<FloorsSetupDTO> floorsSetupList = objectMapper.readValue(tenantLocation.getFloorsSetup(), new TypeReference<>() {
                        });
                        for (FloorsSetupDTO floorsSetupDTO : floorsSetupList) {
                            TenantLocationFloor floor = new TenantLocationFloor();
                            floor.setName(floorsSetupDTO.getFloorName());
                            floor.setTenantLocation(tenantLocation);
                            floor.setRoomStartNumber(floorsSetupDTO.getRoomStartNumber());
                            floor.setRoomEndNumber(floorsSetupDTO.getRoomEndNumber());

                            for (int i = floorsSetupDTO.getRoomStartNumber(); i <= floorsSetupDTO.getRoomEndNumber(); i++) {
                                TenantLocationFloorRoom room = new TenantLocationFloorRoom();
                                room.setName(i);
                                room.setActive(true);
                                room.setQrCode(UUID.randomUUID().toString());

                                floor.addRoom(room);
                            }

                            totalNumberOfRoomsRequested += floor.getRooms().size();

                            tenantLocation.addFloor(floor);
                        }

                        locationsToUpdate.add(tenantLocation);
                    } catch (JsonProcessingException e) {
                        log.error("Invalid floors configuration");
                    }
                }
            }

            if (totalNumberOfRoomsRequested <= tenant.getAllowedRooms() && !locationsToUpdate.isEmpty()) {
                tenantLocationService.updateAll(locationsToUpdate);
            } else {
                throw new BadRequestException("Number of allowed rooms exceeded", ErrorCodeEnum.NUMBER_OF_ALLOWED_ROOMS_EXCEEDED.getValue());
            }
        }

        Iterable<User> users = userService.getAllByTenantAndRole(tenant.getId());

        for (User user : users) {
            final String token = UUID.randomUUID().toString();

            userService.createVerificationTokenFor(user, token);

            final String confirmationUrl = request.getScheme() + "://" + appProperties.getWebAppURL() + "/confirmation?token=" + token;

            Map<String, Object> model = new HashMap<>();
            model.put("firstName", user.getFirstName());
            model.put("email", user.getEmail());
            model.put("confirmationUrl", confirmationUrl);

            String lang = user.getLanguage() != null ? user.getLanguage() : tenant.getDefaultLanguage();
            emailService.sendEmail(user.getEmail(),
                    translationService.translate("email.new-account.subject", new String[]{}, lang),
                    EmailUtil.geContentFromTemplate(freeMarkerConfigurer, model, "new-account-email.ftl", lang), lang);
        }

        tenant.setOnboardingComplete(true);
        tenantService.update(tenant);

        return ResponseEntity.ok("{\"status\": \"OK\"}");
    }

    private boolean checkCategoryUsage(Tenant tenant, Integer categoryId) {
        boolean inUse = false;
        if (tenant.getLocations() != null) {
            for (TenantLocation tenantLocation : tenant.getLocations()) {
                if (tenantLocation.getCategories() != null) {
                    for (TenantCategory tenantCategory : tenantLocation.getCategories()) {
                        if (tenantCategory.getId().intValue() == categoryId.intValue()) {
                            inUse = true;
                            break;
                        }
                    }
                }
            }
        }
        return inUse;
    }
}
