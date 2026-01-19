package ro.newtab.menteno.core.dto;

import lombok.Data;

@Data
public class FloorsSetupDTO {
    private String floorName;
    private int roomStartNumber;
    private int roomEndNumber;
}
