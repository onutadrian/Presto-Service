package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;

import java.util.List;
import java.util.UUID;

public interface TenantRoomService {
    Iterable<TenantLocationFloorRoom> search(Long floor, Integer name);

    TenantLocationFloorRoom findById(Long id) throws EntityNotFoundException;

    List<TenantLocationFloorRoom> getAll(UUID location);

    List<TenantLocationFloorRoom> getAllBetween(int roomStartNumber, int roomEndNumber, UUID location);
}
