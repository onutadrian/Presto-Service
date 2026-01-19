package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.TenantDTO;
import ro.newtab.menteno.core.dto.TenantLocationDTO;
import ro.newtab.menteno.core.dto.response.TenantDetailsResponse;
import ro.newtab.menteno.core.dto.response.TenantListResponse;
import ro.newtab.menteno.core.dto.response.TenantProfileResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant")
public class Tenant {
    @Id
    private UUID id;
    @Column
    private String name;
    @Column
    private boolean onboardingComplete;
    @Column
    private short allowedLocations;
    @Column
    private int allowedRooms;
    @Column
    private String contactFirstName;
    @Column
    private String contactLastName;
    @Column
    private String contactEmail;
    @Column
    private String contactPhone;
    @Column
    private String vatId;
    @Column
    private String billingAddress;
    @Column
    private boolean demoAccount;
    @Column
    private String defaultLanguage;
    @Column
    private boolean enabled;

    @OneToMany(
            mappedBy = "tenant",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @jakarta.persistence.OrderBy(value = "id")
    private List<TenantCategory> categories = new ArrayList<>();

    @OneToMany(
            mappedBy = "tenant",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @jakarta.persistence.OrderBy(value = "position")
    private List<TenantLocation> locations = new ArrayList<>();

    public TenantDTO toDTO(String language, boolean includeCategories, boolean includeLocations, boolean includeLocationImage, boolean includeLocationDetails, boolean includeFloorsSetup, boolean includeRooms) {
        TenantDTO tenantDTO = new TenantDTO();
        tenantDTO.setId(id);
        tenantDTO.setName(name);
        tenantDTO.setOnboardingComplete(onboardingComplete);
        tenantDTO.setAllowedLocations(allowedLocations);
        tenantDTO.setEnabled(enabled);

        if (includeCategories) {
            List<TenantCategoryDTO> categoryDTOS = new ArrayList<>();
            for (TenantCategory tenantCategory : categories) {
                categoryDTOS.add(tenantCategory.toDTO(language));
            }
            tenantDTO.setCategories(categoryDTOS);
        }

        if (includeLocations) {
            List<TenantLocationDTO> locationDTOS = new ArrayList<>();
            for (TenantLocation tenantLocation : locations) {
                locationDTOS.add(tenantLocation.toDTO(language, includeLocationImage, includeLocationDetails, includeFloorsSetup, includeRooms));
            }
            tenantDTO.setLocations(locationDTOS);
        }

        return tenantDTO;
    }

    public TenantDetailsResponse toDetails() {
        TenantDetailsResponse tenantDetailsResponse = new TenantDetailsResponse();
        tenantDetailsResponse.setName(name);
        tenantDetailsResponse.setAllowedLocations(allowedLocations);
        tenantDetailsResponse.setAllowedRooms(allowedRooms);
        tenantDetailsResponse.setAccountFirstName(contactFirstName);
        tenantDetailsResponse.setAccountLastName(contactLastName);
        tenantDetailsResponse.setContactPhone(contactPhone);
        tenantDetailsResponse.setBillingAddress(billingAddress);
        tenantDetailsResponse.setAccountEmail(contactEmail);
        tenantDetailsResponse.setVatId(vatId);
        tenantDetailsResponse.setLanguage(defaultLanguage);
        tenantDetailsResponse.setEnabled(enabled);

        return tenantDetailsResponse;
    }

    public TenantListResponse toListResponse() {
        TenantListResponse tenantListResponse = new TenantListResponse();
        tenantListResponse.setDemoAccount(demoAccount);
        tenantListResponse.setName(name);
        tenantListResponse.setContactPersonFirstName(contactFirstName);
        tenantListResponse.setContactPersonLastName(contactLastName);
        tenantListResponse.setContactEmail(contactEmail);
        tenantListResponse.setId(id);
        tenantListResponse.setEnabled(enabled);
        tenantListResponse.setLanguage(defaultLanguage);
        if (locations != null) {
            tenantListResponse.setLocationCount(locations.size());
            int roomCount = 0;
            for (TenantLocation tenantLocation : locations) {
                for (TenantLocationFloor tenantLocationFloor : tenantLocation.getFloors()) {
                    if (tenantLocationFloor.getRooms() != null) {
                        roomCount += tenantLocationFloor.getRooms().size();
                    }
                }

            }
            tenantListResponse.setRoomCount(roomCount);
        } else {
            tenantListResponse.setLocationCount(0);
        }

        return tenantListResponse;
    }


    public TenantProfileResponse toProfile() {
        TenantProfileResponse response = new TenantProfileResponse();
        response.setName(name);
        response.setContactFirstName(contactFirstName);
        response.setContactLastName(contactLastName);
        response.setContactEmail(contactEmail);
        response.setContactPhone(contactPhone);
        response.setVatId(vatId);
        response.setBillingAddress(billingAddress);
        return response;
    }

    public void addTenantCategory(TenantCategory tenantCategory) {
        categories.add(tenantCategory);
        tenantCategory.setTenant(this);
    }

    public void removeTenantCategory(TenantCategory tenantCategory) {
        categories.remove(tenantCategory);
        tenantCategory.setTenant(null);
    }

    public void addTenantLocation(TenantLocation tenantLocation) {
        locations.add(tenantLocation);
        tenantLocation.setTenant(this);
    }

    public void removeTenantLocation(TenantLocation tenantLocation) {
        locations.remove(tenantLocation);
        tenantLocation.setTenant(null);
    }
}
