package ro.newtab.menteno.core.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class TenantLocationDTO {
    private UUID id;
    private String name;
    private String logoImageName;
    private String logoImageType;
    private byte[] logoImageContent;
    private Integer position;
    List<TenantCategoryDTO> categories;
    List<TenantLocationFloorDTO> floors;
    List<FloorsSetupDTO> floorsSetup;
}
