package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;

@Data
public class UserListResponse {
    private Long id;
    private String name;
    private ERole role;
    private String profileImage;
    private TeamMemberStatus status;
    private String phone;
    private String email;
    private int waiting;
    private int urgent;
    private int normal;
}
