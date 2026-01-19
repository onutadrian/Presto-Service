package ro.newtab.menteno.core.common.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.model.Tenant;

import java.util.UUID;

public interface TenantService {
    Tenant create(Tenant tenant);
    Page<Tenant> getAll(String name, Pageable pageable);
    Tenant findById(UUID id) throws EntityNotFoundException;
    void update(Tenant tenant);

    int countRooms(UUID id);
}
