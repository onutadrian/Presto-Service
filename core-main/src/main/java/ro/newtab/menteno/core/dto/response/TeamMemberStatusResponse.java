package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;

@Data
public class TeamMemberStatusResponse {
    private Long id;
    private String name;
    private String profileImage;
    private TeamMemberStatus status;
}
