package ro.newtab.menteno.core.dto;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;
import ro.newtab.menteno.core.dto.response.TeamMemberStatusResponse;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkOrderDTO {
    private Long id;
    private String description;
    private TenantCategoryDTO category;
    private TenantLocationFloorRoomDTO room;
    private List<WorkOrderHistoryDTO> history;
    private List<WorkOrderPhotoDTO> photos;
    private List<TeamMemberStatusResponse> team;
    private LocalDateTime lastModified;
    private LocalDateTime createdDate;
    private LocalDateTime assignDate;
    private WorkOrderStatus status;
    private WorkOrderPriority priority;
    private String lastModifiedBy;
    private String comment;
    private String locationName;
}
