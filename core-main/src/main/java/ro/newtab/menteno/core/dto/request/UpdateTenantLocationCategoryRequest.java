package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.util.UUID;

@Data
public class UpdateTenantLocationCategoryRequest {
    private UUID locationId;
    private int categoryId;
}
