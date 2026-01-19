package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class StatusTimeChartResponse {
    private List<String> barChartLabels;
    private List<StatusTimeChartDataResponse> barChartData;
}
