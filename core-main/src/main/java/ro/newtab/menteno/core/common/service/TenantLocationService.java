package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.model.Tenant;
import ro.newtab.menteno.core.db.model.TenantLocation;

import java.util.List;
import java.util.UUID;

public interface TenantLocationService {
    TenantLocation findByIdAndTenant(UUID id, Tenant tenant) throws EntityNotFoundException;

    TenantLocation findById(UUID id) throws EntityNotFoundException;

    void update(TenantLocation tenantLocation);

    void updateAll(List<TenantLocation> tenantLocations);
}
