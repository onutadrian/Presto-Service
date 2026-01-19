package ro.newtab.menteno.core.dto.request;

import lombok.Data;

@Data
public class CategoryUserChartElement {
    private String name;
    private long asu = 0;
    private long seu = 0;
    private long asn = 0;
    private long sen = 0;
}
