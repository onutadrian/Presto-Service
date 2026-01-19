package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;
import ro.newtab.menteno.core.dto.TenantLocationFloorRoomDTO;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkOrderListResponse {
    private Long id;
    private WorkOrderPriority priority;
    private WorkOrderStatus status;
    private String category;
    private String description;
    private List<TeamMemberStatusResponse> team;
    private LocalDateTime creationDateTime;
    private LocalDateTime startDateTime;
    private String resolutionTime = "0h0m";
    private String currentWorkTime = "00:00";
    private TenantLocationFloorRoomDTO room;
    private String locationName;
}
