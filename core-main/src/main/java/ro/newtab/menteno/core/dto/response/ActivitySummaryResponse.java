package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

@Data
public class ActivitySummaryResponse {
    private WorkOrderStatus workOrderStatus;
    private String userName;
    private String profileImage;
    private Long resolutionTime;
    private Long workOrderId;
    private String date;
}
