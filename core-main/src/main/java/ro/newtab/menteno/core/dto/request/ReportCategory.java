package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ReportCategory {
    private String name;
    private int t = 0;
    private int u = 0;
    private int n = 0;
    private long asu = 0;
    private long asn = 0;
    private long seu = 0;
    private long sen = 0;
    private List<CategoryUserChartElement> us = new ArrayList<>();

}
