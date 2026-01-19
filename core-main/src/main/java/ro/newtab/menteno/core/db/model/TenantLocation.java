package ro.newtab.menteno.core.db.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.log4j.Log4j2;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.dto.FloorsSetupDTO;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.TenantLocationDTO;
import ro.newtab.menteno.core.dto.TenantLocationFloorDTO;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant_location")
@Log4j2
public class TenantLocation {
    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    @Column
    private String name;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String floorsSetup;
    @Column
    private String logoImageType;
    @Column
    private Integer position;
    @Lob
    @JdbcTypeCode(Types.VARBINARY)
    @Column(name = "logo_image_content")
    private byte[] logoImageContent;
    @OneToMany(
            mappedBy = "tenantLocation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<TenantLocationFloor> floors = new ArrayList<>();
    @ManyToMany(cascade = {
            CascadeType.DETACH
    }, fetch = FetchType.EAGER)
    @JoinTable(name = "tenant_location_category",
            joinColumns = @JoinColumn(name = "tenant_location_id"),
            inverseJoinColumns = @JoinColumn(name = "tenant_category_id"))
    private List<TenantCategory> categories = new ArrayList<>();
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    private Tenant tenant;

    public TenantLocationDTO toDTO(String language, boolean includeHotelLogo, boolean includeLocationDetails, boolean includeFloorsSetup, boolean includeRooms) {
        TenantLocationDTO tenantLocationDTO = new TenantLocationDTO();
        tenantLocationDTO.setId(id);
        tenantLocationDTO.setName(name);
        tenantLocationDTO.setPosition(position);

        if (includeHotelLogo && logoImageType != null && logoImageContent != null) {
            tenantLocationDTO.setLogoImageName("logo_" + id);
            tenantLocationDTO.setLogoImageType(logoImageType);
            tenantLocationDTO.setLogoImageContent(ImageLib.decompressBytes(logoImageContent));
        }

        if (includeFloorsSetup && floorsSetup != null) {
            final ObjectMapper objectMapper = new ObjectMapper();
            List<FloorsSetupDTO> floorsSetupList = null;
            try {
                floorsSetupList = objectMapper.readValue(floorsSetup, new TypeReference<>() {
                });
            } catch (JsonProcessingException e) {
                log.error("Invalid floors configuration");
            }
            tenantLocationDTO.setFloorsSetup(floorsSetupList);
        }

        if (includeLocationDetails) {
            List<TenantLocationFloorDTO> tenantLocationFloorDTOS = new ArrayList<>();
            for (TenantLocationFloor tenantLocationFloor : floors) {
                tenantLocationFloorDTOS.add(tenantLocationFloor.toDTO(includeRooms));
            }
            tenantLocationDTO.setFloors(tenantLocationFloorDTOS);
        }

        if (categories != null) {
            List<TenantCategoryDTO> tenantLocationCategoriesDTOS = new ArrayList<>();
            for (TenantCategory tenantCategory : categories) {
                tenantLocationCategoriesDTOS.add(tenantCategory.toDTO(language));
            }
            tenantLocationDTO.setCategories(tenantLocationCategoriesDTOS);
        }
        return tenantLocationDTO;
    }

    public void addFloor(TenantLocationFloor floor) {
        floor.setTenantLocation(this);
        floors.add(floor);
    }
}
