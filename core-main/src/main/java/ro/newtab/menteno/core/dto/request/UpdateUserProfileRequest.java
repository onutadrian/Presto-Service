package ro.newtab.menteno.core.dto.request;

import lombok.Data;

@Data
public class UpdateUserProfileRequest {
    private String firstName;
    private String lastName;
    private String language;
}
