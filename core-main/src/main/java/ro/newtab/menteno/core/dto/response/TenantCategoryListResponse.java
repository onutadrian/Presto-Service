package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.Map;

@Data
public class TenantCategoryListResponse {
    private Integer id;
    private Map<String, String> name;
}
