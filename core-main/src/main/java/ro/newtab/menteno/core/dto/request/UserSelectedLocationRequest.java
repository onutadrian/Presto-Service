package ro.newtab.menteno.core.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.dto.OnboardingUserLocation;

import java.util.List;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserSelectedLocationRequest {
    @NotNull
    private UUID locationId;
}
