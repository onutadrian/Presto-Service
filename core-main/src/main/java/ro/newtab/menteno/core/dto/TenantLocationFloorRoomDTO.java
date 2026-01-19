package ro.newtab.menteno.core.dto;

import lombok.Data;

@Data
public class TenantLocationFloorRoomDTO {
    private Long id;
    private String name;
    private String qrCode;
    private boolean active;
    private TenantLocationFloorDTO floor;
}
