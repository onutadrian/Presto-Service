package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CalendarWeekResponse implements Comparable<CalendarWeekResponse> {
    private LocalDate date;
    private int count;

    private List<WorkOrderListResponse> workOrders;

    @Override
    public int compareTo(CalendarWeekResponse o) {
        return this.date.compareTo(o.getDate());
    }
}
