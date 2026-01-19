package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class DashboardEfficiencyResponse {
    private long timeToSolveUrgent;
    private double urgentPercent;
    private double timeToSolveNormal;
    private double normalPercent;
}
