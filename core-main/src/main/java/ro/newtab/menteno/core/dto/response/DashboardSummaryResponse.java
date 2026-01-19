package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

import java.util.List;
import java.util.Map;

@Data
public class DashboardSummaryResponse {
    Map<WorkOrderStatus, List<WorkOrderListResponse>> results;
}
