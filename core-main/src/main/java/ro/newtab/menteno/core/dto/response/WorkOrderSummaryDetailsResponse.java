package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;

import java.util.List;

@Data
public class WorkOrderSummaryDetailsResponse {
    private String description;
    private WorkOrderPriority priority;
    private String category;
    private List<TeamMemberStatusResponse> team;
    private String time;
}
