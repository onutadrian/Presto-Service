package ro.newtab.menteno.core.authentication.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.dto.UserUnavailabilityDTO;
import ro.newtab.menteno.core.dto.response.LocationImageResponse;
import ro.newtab.menteno.core.dto.response.UserTenantLocationProfileResponse;

import java.util.List;
import java.util.UUID;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDTO {
    private Long id;
    @NotNull(message = "The field email is required")
    @Email(message = "The format of the email is invalid")
    private String email;
    @NotNull(message = "The field first name is required")
    private String firstName;
    @NotNull(message = "The field last name is required")
    private String lastName;
    private String phone;
    @JsonIgnore
    private String password;
    private List<ERole> roles;
    private List<UserTenantLocationProfileResponse> locations;
    private UUID selectedLocation;
    private LocationImageResponse selectedLocationImage;
    private List<UserUnavailabilityDTO> unavailabilities;
    private boolean enabled;
    private boolean mfaEnabled;
    private String language;
    private UUID tenantId;
    private String profileImageName;
    private String profileImageType;
    private byte[] profileImageContent;
    private boolean onboardingCompleted;
    private boolean deleted;
    private String profileImage;
}
