package ro.newtab.menteno.core.authentication.dto.request;

import lombok.Data;

@Data
public class PasswordChangeRequest {
    private String password;
    private String newPassword;
}
