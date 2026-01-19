package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.Collection;

@Data
public class StatusTimeChartDataResponse {
    private Collection<Short> data;
    private String label;
}
