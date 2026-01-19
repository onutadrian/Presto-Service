package ro.newtab.menteno.core.authentication.dto.request;

import lombok.Data;

@Data
public class ActivateMFARequest {
    private String token;
}
