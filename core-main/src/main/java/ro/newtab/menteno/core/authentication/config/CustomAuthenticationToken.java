package ro.newtab.menteno.core.authentication.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public class CustomAuthenticationToken extends UsernamePasswordAuthenticationToken {

    private final String code;

    public CustomAuthenticationToken(String principal, String credentials, String code) {
        super(principal, credentials);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

