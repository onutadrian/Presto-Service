package ro.newtab.menteno.core.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.repository.RoleRepository;
import ro.newtab.menteno.core.authentication.repository.UserRepository;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.*;
import ro.newtab.menteno.core.common.service.impl.TranslationService;
import ro.newtab.menteno.core.common.utilities.EmailUtil;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.common.utilities.PasswordGenerator;
import ro.newtab.menteno.core.db.key.CategoryLocationCompositeKey;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.dto.TenantDTO;
import ro.newtab.menteno.core.dto.request.*;
import ro.newtab.menteno.core.dto.response.*;

import java.io.IOException;
import java.security.Principal;
import java.util.*;

import static org.springframework.web.bind.annotation.RequestMethod.PUT;

@RestController
@CrossOrigin
@RequestMapping("/tenant")
@RequiredArgsConstructor
@Log4j2
public class TenantController {
    private final TenantService tenantService;
    private final TenantLocationService tenantLocationService;
    private final TranslationService translationService;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AppProperties appProperties;
    private final EmailService emailService;
    private final FreeMarkerConfigurer freeMarkerConfigurer;
    private final TenantCategoryService tenantCategoryService;
    private final TenantLocationCategoryService tenantLocationCategoryService;
    private final UserTenantLocationService userTenantLocationService;
    private final DocumentService documentService;
    private final TenantRoomService tenantRoomService;

    @PostMapping
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public ResponseEntity<TenantDTO> create(HttpServletRequest request, @Valid @RequestBody SaveTenantRequest tenantRequest) throws BadRequestException {
        boolean userExists = userService.emailExists(tenantRequest.getAccountEmail());
        if (userExists) {
            throw new BadRequestException("An account with this email address is already registered", ErrorCodeEnum.USER_ALREADY_EXISTS.getValue());
        }

        Tenant tenant = new Tenant();
        tenant.setName(tenantRequest.getName());
        tenant.setId(UUID.randomUUID());
        tenant.setOnboardingComplete(false);
        tenant.setDefaultLanguage(tenantRequest.getLanguage());
        tenant.setAllowedLocations(tenantRequest.getAllowedLocations());
        tenant.setAllowedRooms(tenantRequest.getAllowedRooms());
        tenant.setVatId(tenantRequest.getVatId());
        tenant.setContactEmail(tenantRequest.getAccountEmail());
        tenant.setContactFirstName(tenantRequest.getAccountFirstName());
        tenant.setContactLastName(tenantRequest.getAccountLastName());
        tenant.setContactPhone(tenantRequest.getContactPhone());
        tenant.setBillingAddress(tenantRequest.getBillingAddress());
        tenant.setEnabled(true);

        if (tenantRequest.getInitialPassword() != null && !tenantRequest.getInitialPassword().isBlank()) {
            tenant.setDemoAccount(true);
        }

        for (int i = 0; i < tenantRequest.getAllowedLocations(); i++) {
            TenantLocation tenantLocation = new TenantLocation();
            String locationName = translationService.translate("tenant.location.name", new String[]{}, tenantRequest.getLanguage()) + " " + (i + 1);
            tenantLocation.setName(locationName);
            tenantLocation.setTenant(tenant);
            tenantLocation.setPosition(i + 1);
            tenant.addTenantLocation(tenantLocation);
        }

        TenantCategory tenantCategory = new TenantCategory();
        Set<TenantCategoryTranslation> translations = new HashSet<>();
        TenantCategoryTranslation englishTranslation = new TenantCategoryTranslation();
        englishTranslation.setTenantCategory(tenantCategory);
        englishTranslation.setLanguage("en");
        englishTranslation.setName(translationService.translate("tenant.category.general", new String[]{}, "en"));
        translations.add(englishTranslation);

        TenantCategoryTranslation romanianTranslation = new TenantCategoryTranslation();
        romanianTranslation.setTenantCategory(tenantCategory);
        romanianTranslation.setLanguage("ro");
        romanianTranslation.setName(translationService.translate("tenant.category.general", new String[]{}, "ro"));
        translations.add(romanianTranslation);

        tenantCategory.setTranslations(translations);

        tenantCategory.setRemovable(false);
        tenantCategory.setTenant(tenant);
        tenant.addTenantCategory(tenantCategory);

        Tenant savedTenant = tenantService.create(tenant);

        User user = new User();
        user.setEmail(tenantRequest.getAccountEmail());
        user.setFirstName(tenantRequest.getAccountFirstName());
        user.setLastName(tenantRequest.getAccountLastName());
        user.setTenantId(savedTenant.getId());
        user.setSelectedLocation(savedTenant.getLocations().get(0).getId());
        user.setPhone(tenantRequest.getContactPhone());
        user.setLanguage(tenantRequest.getLanguage());
        Set<Role> roleSet = new HashSet<>();
        Optional<Role> role = roleRepository.findByName(ERole.ROLE_TENANT_ADMIN);
        role.ifPresent(roleSet::add);

        user.setRoles(roleSet);

        if (tenantRequest.getInitialPassword() != null) {
            user.setPassword(passwordEncoder.encode(tenantRequest.getInitialPassword()));
            user.setEnabled(true);
            user.setAccountNonExpired(true);
            user.setCredentialsNonExpired(true);
            user.setAccountNonLocked(true);
        } else {
            String password = PasswordGenerator.generatePassword();
            user.setPassword(passwordEncoder.encode(password));
            user.setAccountNonExpired(true);
            user.setAccountNonLocked(true);
            user.setEnabled(false);
            user.setCredentialsNonExpired(true);
        }

        final User registered = userRepository.save(user);

        if (!tenant.isDemoAccount()) {
            final String token = UUID.randomUUID().toString();

            userService.createVerificationTokenFor(registered, token);

            final String confirmationUrl = request.getScheme() + "://" + appProperties.getWebAppURL() + "/confirmation?token=" + token;

            Map<String, Object> model = new HashMap<>();
            model.put("firstName", registered.getFirstName());
            model.put("email", registered.getEmail());
            model.put("confirmationUrl", confirmationUrl);

            String lang = registered.getLanguage() != null ? registered.getLanguage() : tenant.getDefaultLanguage();
            emailService.sendEmail(user.getEmail(), translationService.translate("email.new-account.subject",
                    null, lang), EmailUtil.geContentFromTemplate(freeMarkerConfigurer, model, "new-account-email.ftl", lang), lang);
        }

        return ResponseEntity.ok(tenant.toDTO("en", false, false, false, false, false, false));
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public void update(@PathVariable("id") UUID id, @Valid @RequestBody UpdateTenantRequest tenantRequest) throws EntityNotFoundException {
        Tenant tenant = tenantService.findById(id);
        tenant.setName(tenantRequest.getName());
        tenant.setContactFirstName(tenantRequest.getAccountFirstName());
        tenant.setContactLastName(tenantRequest.getAccountLastName());
        tenant.setContactPhone(tenantRequest.getContactPhone());
        tenant.setBillingAddress(tenantRequest.getBillingAddress());
        tenant.setContactEmail(tenantRequest.getAccountEmail());
        tenant.setDefaultLanguage(tenantRequest.getLanguage());
        tenant.setVatId(tenantRequest.getVatId());
        tenant.setAllowedRooms(tenantRequest.getAllowedRooms());

        if (tenantRequest.getAllowedLocations() > tenant.getAllowedLocations()) {
            for (int i = tenant.getAllowedLocations(); i < tenantRequest.getAllowedLocations(); i++) {
                TenantLocation tenantLocation = new TenantLocation();
                String locationName = translationService.translate("tenant.location.name", new String[]{}, tenantRequest.getLanguage()) + " " + (i + 1);
                tenantLocation.setName(locationName);
                tenantLocation.setTenant(tenant);
                tenantLocation.setPosition(i + 1);
                tenant.addTenantLocation(tenantLocation);
            }
        }

        tenantService.update(tenant);
    }

    @PutMapping(value = "/locations/{id}/name")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void changeLocationName(Principal principal, @PathVariable("id") UUID id, @Valid @RequestBody UpdateLocationNameRequest updateLocationNameRequest) throws EntityNotFoundException, BadRequestException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(id, tenant);
        tenantLocation.setName(updateLocationNameRequest.getName());

        tenantLocationService.update(tenantLocation);
    }

    @RequestMapping(method = PUT, value = "/locations/{id}/photo", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<LocationImageResponse> updateLocationPhoto(Authentication auth, @PathVariable("id") UUID id, @RequestParam(value = "image") MultipartFile image) throws IOException, EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Tenant tenant = tenantService.findById(userDetails.getTenantId());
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
    public void removeLocationPhoto(Authentication auth, @PathVariable("id") UUID id) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        Tenant tenant = tenantService.findById(userDetails.getTenantId());
        TenantLocation tenantLocation = tenantLocationService.findByIdAndTenant(id, tenant);
        tenantLocation.setLogoImageType(null);
        tenantLocation.setLogoImageContent(null);

        tenantLocationService.update(tenantLocation);
    }

    @PutMapping(value = "/locations/{id}/floors")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void addFloor(Principal principal, @PathVariable("id") UUID id, @Valid @RequestBody SaveFloorRequest floorRequest) throws EntityNotFoundException, BadRequestException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());
        TenantLocation tenantLocation = tenantLocationService.findById(id);

        int totalNumberOfRooms = tenantService.countRooms(user.getTenantId());

        TenantLocationFloor floor = new TenantLocationFloor();
        floor.setName(floorRequest.getFloorName());
        floor.setRoomStartNumber(floorRequest.getRoomStartNumber());
        floor.setRoomEndNumber(floorRequest.getRoomEndNumber());

        for (int i = floorRequest.getRoomStartNumber(); i <= floorRequest.getRoomEndNumber(); i++) {
            TenantLocationFloorRoom room = new TenantLocationFloorRoom();
            room.setName(i);
            room.setActive(true);
            room.setQrCode(UUID.randomUUID().toString());

            floor.addRoom(room);
        }

        if (totalNumberOfRooms + floor.getRooms().size() <= tenant.getAllowedRooms()) {
            tenantLocation.addFloor(floor);
            tenantLocationService.update(tenantLocation);
        } else {
            throw new BadRequestException("Number of allowed rooms exceeded", ErrorCodeEnum.NUMBER_OF_ALLOWED_ROOMS_EXCEEDED.getValue());
        }
    }

    @PutMapping(value = "/category/enable")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void enableLocationCategory(@Valid @RequestBody UpdateTenantLocationCategoryRequest request) throws EntityNotFoundException {
        TenantLocationCategory existingTenantLocationCategory = tenantLocationCategoryService.find(request.getLocationId(), request.getCategoryId());
        if (existingTenantLocationCategory == null) {
            TenantLocationCategory tenantLocationCategory = new TenantLocationCategory();
            CategoryLocationCompositeKey id = new CategoryLocationCompositeKey();
            id.setTenantCategory(tenantCategoryService.findById(request.getCategoryId()));
            id.setTenantLocation(tenantLocationService.findById(request.getLocationId()));
            tenantLocationCategory.setId(id);

            tenantLocationCategoryService.create(tenantLocationCategory);
        }
    }

    @PutMapping(value = "/category/disable")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    @Transactional
    public void disableLocationCategory(@Valid @RequestBody UpdateTenantLocationCategoryRequest request) throws BadRequestException {
        TenantLocationCategory existingTenantLocationCategory = tenantLocationCategoryService.find(request.getLocationId(), request.getCategoryId());

        if (existingTenantLocationCategory != null) {
            boolean inUse = categoryInUse(existingTenantLocationCategory.getId().getTenantCategory().getId());
            if (!inUse) {
                tenantLocationCategoryService.remove(existingTenantLocationCategory);
                userTenantLocationService.delete(existingTenantLocationCategory.getId().getTenantLocation().getId(), existingTenantLocationCategory.getId().getTenantCategory().getId());
            } else {
                throw new BadRequestException("Cannot remove category", ErrorCodeEnum.CATEGORY_IN_USE.getValue());
            }
        }
    }

    @PutMapping(value = "/{id}/enable")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public void enable(@PathVariable("id") UUID id) throws EntityNotFoundException {
        Tenant tenant = tenantService.findById(id);
        tenant.setEnabled(true);
        List<User> tenantUsers = userService.getAllByTenant(tenant.getId());
        for (User user : tenantUsers) {
            user.setEnabled(true);
        }

        userService.updateAll(tenantUsers);

    }

    @PutMapping(value = "/{id}/disable")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public void disable(@PathVariable("id") UUID id) throws EntityNotFoundException {
        Tenant tenant = tenantService.findById(id);
        tenant.setEnabled(false);
        List<User> tenantUsers = userService.getAllByTenant(tenant.getId());
        for (User user : tenantUsers) {
            user.setEnabled(false);
        }
        userService.updateAll(tenantUsers);
    }

    @GetMapping(produces = "application/json", value = "/{id}")
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public ResponseEntity<TenantDetailsResponse> get(@PathVariable UUID id) throws EntityNotFoundException {
        Tenant tenant = tenantService.findById(id);
        return new ResponseEntity<>(tenant.toDetails(), HttpStatus.OK);
    }

    @GetMapping(produces = "application/json")
    @PreAuthorize("hasRole('ROLE_SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> list(@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String name) {
        Sort sort = Sort.by("name").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Tenant> tenants = tenantService.getAll(name, pageable);

        List<TenantListResponse> tenantListResponse = new ArrayList<>();
        for (Tenant tenant : tenants) {
            tenantListResponse.add(tenant.toListResponse());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("results", tenantListResponse);
        response.put("currentPage", tenants.getNumber());
        response.put("totalItems", tenants.getTotalElements());
        response.put("totalPages", tenants.getTotalPages());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping(produces = "application/json", value = "/locations")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<TenantDTO> get(Principal principal) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        return new ResponseEntity<>(tenant.toDTO(user.getLanguage(), true, true, true, true, false, true), HttpStatus.OK);
    }


    @GetMapping(produces = "application/json", value = "/locations/setup")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<TenantDTO> getLocationsSetup(Principal principal) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

        return new ResponseEntity<>(tenant.toDTO(user.getLanguage(), true, true, true, true, false, false), HttpStatus.OK);
    }

    @PostMapping(value = "/categories")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<?> addTenantCategory(Principal principal, @Valid @RequestBody SaveTenantCategoryRequest request) throws EntityNotFoundException {
        User user = userService.find(principal.getName());
        Tenant tenant = tenantService.findById(user.getTenantId());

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

        TenantCategory response = tenantCategoryService.create(tenantCategory);

        return new ResponseEntity<>(response.toDTO(user.getLanguage()), HttpStatus.OK);
    }

    @DeleteMapping(value = "/categories/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public void removeCategory(Authentication auth, @PathVariable("id") Integer id) throws EntityNotFoundException, BadRequestException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        TenantCategory tenantCategory = tenantCategoryService.findByIdAndTenant(id, userDetails.getTenantId());

        boolean inUse = categoryInUse(tenantCategory.getId());

        if (tenantCategory.isRemovable() && !inUse) {
            tenantCategoryService.delete(tenantCategory);
        } else {
            throw new BadRequestException("Cannot remove category", ErrorCodeEnum.CATEGORY_IN_USE.getValue());
        }
    }

    @GetMapping("/download-qr")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<Resource> downloadQr(Principal principal, @RequestParam("location") UUID location, @RequestParam("roomStartNumber") Integer roomStartNumber, @RequestParam("roomEndNumber") Integer roomEndNumber, @RequestParam("lang") String lang, HttpServletRequest request) throws Exception {
        String url = request.getScheme() + "://" + appProperties.getWebAppURL();
        List<TenantLocationFloorRoom> rooms = tenantRoomService.getAllBetween(roomStartNumber, roomEndNumber, location);
        return documentService.downloadQrCodes(url, rooms, lang);
    }

    @GetMapping(produces = "application/json", value = "/profile")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<TenantProfileResponse> getProfile(Authentication auth) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        return new ResponseEntity<>(tenant.toProfile(), HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/locations/search")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_SUPER_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<TenantLocationSearchResponse>> search(Authentication auth) throws EntityNotFoundException {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        Tenant tenant = tenantService.findById(userDetails.getTenantId());

        List<TenantLocationSearchResponse> response = new ArrayList<>();
        if (tenant.getLocations() != null) {
            for (TenantLocation tenantLocation : tenant.getLocations()) {
                TenantLocationSearchResponse tenantLocationSearchResponse = new TenantLocationSearchResponse();
                tenantLocationSearchResponse.setId(tenantLocation.getId());
                tenantLocationSearchResponse.setName(tenantLocation.getName());

                response.add(tenantLocationSearchResponse);
            }
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private boolean categoryInUse(Integer categoryId) {
        return userTenantLocationService.categoryInUse(categoryId);
    }
}
