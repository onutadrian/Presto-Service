package ro.newtab.menteno.core.dto.request;

import lombok.Data;

@Data
public class UserReportDetailInformation {
    private long totalNormalWorkOrders = 0;
    private long totalUrgentWorkOrders = 0;
    private long totalUrgentMinutesAssignedToStart = 0;
    private long totalNormalMinutesAssignedToStart = 0;
    private long totalUrgentMinutesStartToEnd = 0;
    private long totalNormalMinutesStartToEnd = 0;
}
