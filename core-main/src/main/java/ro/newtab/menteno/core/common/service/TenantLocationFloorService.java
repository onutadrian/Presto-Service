package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.db.model.TenantLocationFloor;

import java.util.Optional;
import java.util.UUID;

public interface TenantLocationFloorService {
    Iterable<TenantLocationFloor> search(UUID location, String name);

    Optional<TenantLocationFloor> get(Long id);
}
