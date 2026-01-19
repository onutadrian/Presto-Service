package ro.newtab.menteno.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantDTO {
    private UUID id;
    private String name;
    private boolean onboardingComplete;
    private short allowedLocations;
    private List<TenantCategoryDTO> categories;
    private List<TenantLocationDTO> locations;
    private boolean demoAccount;
    private boolean enabled;
}
