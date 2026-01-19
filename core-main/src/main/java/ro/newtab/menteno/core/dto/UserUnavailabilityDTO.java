package ro.newtab.menteno.core.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserUnavailabilityDTO {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
}
