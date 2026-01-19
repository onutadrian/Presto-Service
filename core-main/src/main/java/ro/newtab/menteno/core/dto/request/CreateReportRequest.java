package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateReportRequest {
    private String startDate;
    private String endDate;
    private List<Long> users;
    private List<Integer> categories;
}
