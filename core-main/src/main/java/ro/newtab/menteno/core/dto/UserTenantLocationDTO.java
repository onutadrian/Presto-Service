package ro.newtab.menteno.core.dto;

import lombok.Data;

@Data
public class UserTenantLocationDTO {

    private Long id;
    private TenantLocationDTO location;
    private TenantCategoryDTO category;
}
