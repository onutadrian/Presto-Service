package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class QRCodesRequest {
    private UUID tenantId;
    private List<RoomRequest> rooms;
}
