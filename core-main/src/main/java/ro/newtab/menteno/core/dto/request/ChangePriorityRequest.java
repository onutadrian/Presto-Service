package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;

@Data
public class ChangePriorityRequest {
    @NotNull
    private WorkOrderPriority priority;
}
