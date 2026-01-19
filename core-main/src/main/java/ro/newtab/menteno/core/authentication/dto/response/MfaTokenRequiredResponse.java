package ro.newtab.menteno.core.authentication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MfaTokenRequiredResponse {
    private boolean mfaRequired;
}
