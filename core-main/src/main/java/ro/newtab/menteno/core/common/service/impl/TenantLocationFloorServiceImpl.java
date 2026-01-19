package ro.newtab.menteno.core.common.service.impl;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.service.TenantLocationFloorService;
import ro.newtab.menteno.core.db.model.QTenantLocationFloor;
import ro.newtab.menteno.core.db.model.TenantLocationFloor;
import ro.newtab.menteno.core.db.repository.TenantLocationFloorRepository;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantLocationFloorServiceImpl implements TenantLocationFloorService {
    private final TenantLocationFloorRepository tenantLocationFloorRepository;

    @Override
    public Iterable<TenantLocationFloor> search(UUID location, String name) {
        QTenantLocationFloor qTenantLocationFloor = QTenantLocationFloor.tenantLocationFloor;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qTenantLocationFloor.tenantLocation.id.eq(location));

        if (name != null) {
            query.and(qTenantLocationFloor.name.containsIgnoreCase(name));
        }

        return tenantLocationFloorRepository.findAll(query);
    }

    @Override
    public Optional<TenantLocationFloor> get(Long id) {
        return tenantLocationFloorRepository.findById(id);
    }

}
