package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import ro.newtab.menteno.core.dto.FloorsSetupDTO;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;

import java.util.List;

@Data
public class SaveLocationRequest {
    @NotEmpty
    private String name;
    //@Size(min = 1, message = "The list must have at least 1 element.")
    //@NotEmpty
    private List<TenantCategoryDTO> categories;
    //@Size(min = 1, message = "The list must have at least 1 element.")
    //@NotEmpty
    private List<FloorsSetupDTO> floorsSetup;

}
