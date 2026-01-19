package ro.newtab.menteno.core.dto.request;

import lombok.Data;

@Data
public class CategoryChartElement {
    private String name;
    private long count = 0;
}
