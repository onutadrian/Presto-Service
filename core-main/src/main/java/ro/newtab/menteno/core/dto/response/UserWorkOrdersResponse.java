package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;

import java.util.ArrayList;
import java.util.List;

@Data
public class UserWorkOrdersResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private ERole role;
    private String phone;
    private byte[] profileImage;
    private String profileImageType;
    private TeamMemberStatus status;
    private int resolved;
    private int assigned;
    private String timeToStartWork;
    private String timeToResolveUrgent;
    private String timeToResolveNormal;

    List<ActivitySummaryResponse> activities = new ArrayList<>();
}
