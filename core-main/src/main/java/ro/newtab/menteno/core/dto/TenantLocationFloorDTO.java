package ro.newtab.menteno.core.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class TenantLocationFloorDTO {
    private Long id;
    private String name;
    private Integer roomStartNumber;
    private Integer roomEndNumber;
    private List<TenantLocationFloorRoomDTO> rooms = new ArrayList<>();
}
