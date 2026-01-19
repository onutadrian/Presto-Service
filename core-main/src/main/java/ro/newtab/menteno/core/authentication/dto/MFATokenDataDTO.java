package ro.newtab.menteno.core.authentication.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class MFATokenDataDTO implements Serializable {
    private String qrCode;
    private String mfaCode;
}
