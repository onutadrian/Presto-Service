package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.dto.FloorsSetupDTO;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.TenantLocationFloorDTO;

import java.util.List;
import java.util.UUID;

@Data
public class TenantLocationSummaryResponse {
    private UUID id;
    private String name;
    private String logoImageName;
    private String logoImageType;
    private byte[] logoImageContent;
    List<TenantCategoryDTO> categories;
    List<TenantLocationFloorDTO> floors;
    List<FloorsSetupDTO> floorsSetup;
}
