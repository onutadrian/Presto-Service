package ro.newtab.menteno.core.dto.request;

import lombok.Data;

@Data
public class SaveFloorRequest {
    private String floorName;
    private int roomStartNumber;
    private int roomEndNumber;
}
