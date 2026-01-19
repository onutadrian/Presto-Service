package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class UserTokenDetailsResponse {
    private String firstName;
    private String lastName;
    private String email;
}
