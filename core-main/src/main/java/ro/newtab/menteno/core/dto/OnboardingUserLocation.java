package ro.newtab.menteno.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.UUID;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OnboardingUserLocation {
    private Long id;
    private UUID locationId;
    private Integer categoryId;
}
