package ro.newtab.menteno.core.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SaveTenantCategoryRequest {
    private Integer id;
    private String name;
}
