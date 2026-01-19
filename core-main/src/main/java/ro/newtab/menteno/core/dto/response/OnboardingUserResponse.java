package ro.newtab.menteno.core.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.dto.OnboardingUserLocation;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OnboardingUserResponse {
    List<OnboardingUserLocation> locations;
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private ERole role;
}
