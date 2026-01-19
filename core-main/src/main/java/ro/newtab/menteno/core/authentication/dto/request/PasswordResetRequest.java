package ro.newtab.menteno.core.authentication.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import ro.newtab.menteno.core.authentication.validation.FieldsValueMatch;
import ro.newtab.menteno.core.authentication.validation.ValidPassword;

@Data
@FieldsValueMatch.List({
        @FieldsValueMatch(
                field = "password",
                fieldMatch = "passwordConfirmation",
                message = "The password doesn't match the password confirmation"
        )
})
public class PasswordResetRequest {
    private String token;
    @ValidPassword
    @NotBlank(message = "The password is required")
    private String password;
    @ValidPassword
    @NotBlank(message = "The password confirmation is required")
    private String passwordConfirmation;
    private String phone;
}
