package ro.newtab.menteno.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;

@Data
@AllArgsConstructor
public class RoomCount {
    private TenantLocationFloorRoom room;
    private long count;
}
