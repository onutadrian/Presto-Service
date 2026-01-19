package ro.newtab.menteno.core.common.utilities;

import org.springframework.security.core.GrantedAuthority;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;

import java.util.Collection;

public class RoleHelper {

    public RoleHelper() {
        throw new IllegalArgumentException("Utility class!");
    }

    public static boolean hasRole(Collection<? extends GrantedAuthority> authorities, ERole eRole) {
        for (GrantedAuthority authority : authorities) {
            if (authority.getAuthority().equals(eRole.name())) {
                return true;
            }
        }
        return false;
    }
}
