package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.dto.TenantLocationFloorDTO;
import ro.newtab.menteno.core.dto.TenantLocationFloorRoomDTO;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant_location_floor")
public class TenantLocationFloor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String name;
    @OneToMany(
            mappedBy = "tenantLocationFloor",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<TenantLocationFloorRoom> rooms = new ArrayList<>();
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    private TenantLocation tenantLocation;
    private Integer roomStartNumber;
    private Integer roomEndNumber;

    public TenantLocationFloorDTO toDTO(boolean includeRooms) {
        TenantLocationFloorDTO tenantLocationFloorDTO = new TenantLocationFloorDTO();
        tenantLocationFloorDTO.setId(id);
        tenantLocationFloorDTO.setName(name);
        tenantLocationFloorDTO.setRoomStartNumber(roomStartNumber);
        tenantLocationFloorDTO.setRoomEndNumber(roomEndNumber);

        if (includeRooms) {
            List<TenantLocationFloorRoomDTO> roomDTOS = new ArrayList<>();
            for (TenantLocationFloorRoom tenantLocationFloorRoom : rooms) {
                roomDTOS.add(tenantLocationFloorRoom.toDTO(false));
            }
            tenantLocationFloorDTO.setRooms(roomDTOS);
        }

        return tenantLocationFloorDTO;
    }

    public void addRoom(TenantLocationFloorRoom room) {
        room.setTenantLocationFloor(this);
        rooms.add(room);
    }
}
