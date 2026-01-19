package ro.newtab.menteno.core.common.service.impl;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.TenantService;
import ro.newtab.menteno.core.db.model.QTenant;
import ro.newtab.menteno.core.db.model.Tenant;
import ro.newtab.menteno.core.db.repository.TenantRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantServiceImpl implements TenantService {
    private final TenantRepository tenantRepository;

    @Override
    public Tenant create(Tenant tenant) {
        return tenantRepository.save(tenant);
    }

    @Override
    public Page<Tenant> getAll(String name, Pageable pageable) {
        QTenant qTenant = QTenant.tenant;
        BooleanBuilder query = new BooleanBuilder();
        if (name != null) {
            query.and(qTenant.name.containsIgnoreCase(name));
        }

        return tenantRepository.findAll(query, pageable);
    }

    public Tenant findById(UUID id) throws EntityNotFoundException {
        return tenantRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public void update(Tenant tenant) {
        tenantRepository.save(tenant);
    }

    @Override
    public int countRooms(UUID id) {
        return tenantRepository.countRooms(id);
    }
}
