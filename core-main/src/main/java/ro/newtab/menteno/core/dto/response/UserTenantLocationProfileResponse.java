package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.TenantLocationDTO;

import java.util.UUID;

@Data
public class UserTenantLocationProfileResponse {
    private UUID id;
    private String name;
}
