package ro.newtab.menteno.core.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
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
import ro.newtab.menteno.core.common.service.TenantCategoryService;
import ro.newtab.menteno.core.common.service.TenantLocationCategoryService;
import ro.newtab.menteno.core.db.model.TenantCategory;
import ro.newtab.menteno.core.db.model.TenantCategoryTranslation;
import ro.newtab.menteno.core.db.model.TenantLocationCategory;
import ro.newtab.menteno.core.db.model.UserTenantLocation;
import ro.newtab.menteno.core.dto.response.TenantCategoryListResponse;
import ro.newtab.menteno.core.dto.response.TenantCategorySearchResponse;

import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/categories")
@RequiredArgsConstructor
@Log4j2
public class TenantCategoryController {
    private final TenantLocationCategoryService tenantLocationCategoryService;
    private final TenantCategoryService tenantCategoryService;
    private final UserService userService;

    @GetMapping(produces = "application/json", value = "/search")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_USER') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<TenantCategorySearchResponse>> searchCategory(Authentication auth, @RequestParam(required = false) UUID location, @RequestParam(required = false) List<Long> users) {

        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());

        UserTenantLocation userTenantLocationNew = null;
        boolean isAdmin = false;
        for (Role role : authUser.getRoles()) {
            if (role.getName().equals(ERole.ROLE_TENANT_ADMIN) || role.getName().equals(ERole.ROLE_TENANT_RECEPTION)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            userTenantLocationNew = authUser.findSelectedLocationById();
        }

        List<TenantLocationCategory> categories = new ArrayList<>();
        if (users != null && !users.isEmpty()) {
            List<TenantCategorySearchResponse> tcResponse = new ArrayList<>();
            Iterable<User> usersList = userService.getUsersByIds(users);
            for (User user : usersList) {
                Set<UserTenantLocation> userTenantLocations = user.getLocations();
                for (UserTenantLocation userTenantLocation : userTenantLocations) {
                    if (userTenantLocation.getLocation().getId().equals(authUser.getSelectedLocation())) {
                        TenantCategorySearchResponse tenantCategorySearchResponse = new TenantCategorySearchResponse();
                        tenantCategorySearchResponse.setName(userTenantLocation.getCategory().toSearchResponse(authUser.getLanguage()).getName());
                        tenantCategorySearchResponse.setId(userTenantLocation.getCategory().getId());
                        tcResponse.add(tenantCategorySearchResponse);
                    }
                }
            }
            return new ResponseEntity<>(tcResponse, HttpStatus.OK);
        } else {
            if (isAdmin) {
                if (location != null) {
                    categories = tenantLocationCategoryService.search(location);
                } else {
                    categories = tenantLocationCategoryService.search(authUser.getSelectedLocation());
                }
            } else {
                TenantLocationCategory category = tenantLocationCategoryService.find(location, userTenantLocationNew.getCategory().getId());
                categories.add(category);
            }
        }

        List<TenantCategorySearchResponse> response = new ArrayList<>();
        for (TenantLocationCategory tenantLocationCategory : categories) {
            TenantCategorySearchResponse tenantCategorySearchResponse = new TenantCategorySearchResponse();
            tenantCategorySearchResponse.setId(tenantLocationCategory.getId().getTenantCategory().getId());
            tenantCategorySearchResponse.setName(tenantLocationCategory.getId().getTenantCategory().toSearchResponse(authUser.getLanguage()).getName());

            response.add(tenantCategorySearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping(produces = "application/json", value = "/list")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    public ResponseEntity<List<TenantCategoryListResponse>> listCategoriesWithTranslations(Authentication auth) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        User authUser = userService.find(userDetails.getUsername());

        List<TenantCategory> tenantCategories = tenantCategoryService.listAll(authUser.getTenantId());

        List<TenantCategoryListResponse> response = new ArrayList<>();
        for (TenantCategory tenantCategory : tenantCategories) {
            TenantCategoryListResponse tenantCategoryListResponse = new TenantCategoryListResponse();
            tenantCategoryListResponse.setId(tenantCategory.getId());

            Map<String, String> nameMap = new HashMap<>();

            for (TenantCategoryTranslation tenantCategoryTranslation : tenantCategory.getTranslations()) {
                nameMap.put(tenantCategoryTranslation.getLanguage(), tenantCategoryTranslation.getName());
            }
            tenantCategoryListResponse.setName(nameMap);

            response.add(tenantCategoryListResponse);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping(value = "/list")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN')")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void updateCategoriesTranslations(@Valid @RequestBody List<TenantCategoryListResponse> request) {
        tenantCategoryService.updateCategoriesTranslations(request);
    }
}
