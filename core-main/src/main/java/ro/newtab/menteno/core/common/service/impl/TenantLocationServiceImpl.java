package ro.newtab.menteno.core.common.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.TenantLocationService;
import ro.newtab.menteno.core.db.model.Tenant;
import ro.newtab.menteno.core.db.model.TenantLocation;
import ro.newtab.menteno.core.db.repository.TenantLocationRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantLocationServiceImpl implements TenantLocationService {

    private final TenantLocationRepository tenantLocationRepository;

    @Override
    public TenantLocation findByIdAndTenant(UUID id, Tenant tenant) throws EntityNotFoundException {
        return tenantLocationRepository.findByIdAndTenant(id, tenant).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public TenantLocation findById(UUID id) throws EntityNotFoundException {
        return tenantLocationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public void update(TenantLocation tenantLocation) {
        tenantLocationRepository.save(tenantLocation);
    }

    @Override
    public void updateAll(List<TenantLocation> tenantLocations) {
        tenantLocationRepository.saveAll(tenantLocations);
    }
}
