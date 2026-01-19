package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CalendarMonthResponse {
    private LocalDate date;
    private int count;
}
