package ro.newtab.menteno.core.dto.request;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

@Data
public class UpdateWorkOrderRequest {
    private WorkOrderPriority priority;
    private WorkOrderStatus status;
    private String team;
}
