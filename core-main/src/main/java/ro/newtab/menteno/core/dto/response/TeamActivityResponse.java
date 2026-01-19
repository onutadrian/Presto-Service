package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class TeamActivityResponse {
    private List<TeamMemberStatusResponse> team;
    private List<ActivitySummaryResponse> activities;
}
