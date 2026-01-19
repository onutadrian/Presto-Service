package ro.newtab.menteno.core.authentication.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@Data
public class JwtRequest implements Serializable {
    private String username;
    private String password;
    private String code;
}
