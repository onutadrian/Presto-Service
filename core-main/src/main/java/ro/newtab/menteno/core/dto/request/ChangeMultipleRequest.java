package ro.newtab.menteno.core.dto.request;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;

import java.util.List;

@Data
public class ChangeMultipleRequest {
    private WorkOrderPriority priority;
    private List<Long> workOrders;
}
