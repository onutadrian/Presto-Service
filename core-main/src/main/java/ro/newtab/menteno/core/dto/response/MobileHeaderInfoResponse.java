package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class MobileHeaderInfoResponse {
    private WorkOrderListResponse workOrderInProgress;
    private int newWorkOrders;
    private MobileWorkOrderStatusResponse tabs;
}
