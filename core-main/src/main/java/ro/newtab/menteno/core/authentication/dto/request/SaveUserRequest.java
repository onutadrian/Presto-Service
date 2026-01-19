package ro.newtab.menteno.core.authentication.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.db.model.TenantCategory;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaveUserRequest {
    private Long id;
    @NotNull(message = "{validation.missingUserEmail}")
    @Email(message = "{validation.invalidUserEmail}")
    private String email;
    @NotNull(message = "The field first name is required")
    private String firstName;
    @NotNull(message = "{validation.missingUserLastName}")
    private String lastName;
    private ERole role;
    private List<TenantCategory> categories;
}
