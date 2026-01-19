package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.dto.TenantLocationFloorRoomDTO;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant_location_floor_room")
public class TenantLocationFloorRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private Integer name;
    @Column
    private String qrCode;
    @Column
    private boolean active;
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    private TenantLocationFloor tenantLocationFloor;

    public TenantLocationFloorRoomDTO toDTO(boolean includeFloor){
        TenantLocationFloorRoomDTO tenantLocationFloorRoomDTO = new TenantLocationFloorRoomDTO();
        tenantLocationFloorRoomDTO.setId(id);
        tenantLocationFloorRoomDTO.setName(name + "");
        tenantLocationFloorRoomDTO.setQrCode(qrCode);
        tenantLocationFloorRoomDTO.setActive(active);

        if (includeFloor) {
            tenantLocationFloorRoomDTO.setFloor(tenantLocationFloor.toDTO(false));
        }
        return tenantLocationFloorRoomDTO;
    }
}
