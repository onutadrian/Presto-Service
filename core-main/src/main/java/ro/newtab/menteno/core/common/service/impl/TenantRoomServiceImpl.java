package ro.newtab.menteno.core.common.service.impl;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.TenantRoomService;
import ro.newtab.menteno.core.db.model.QTenantLocationFloorRoom;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;
import ro.newtab.menteno.core.db.repository.TenantLocationFloorRoomRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantRoomServiceImpl implements TenantRoomService {

    private final TenantLocationFloorRoomRepository tenantLocationFloorRoomRepository;

    @Override
    public TenantLocationFloorRoom findById(Long id) throws EntityNotFoundException {
        return tenantLocationFloorRoomRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public List<TenantLocationFloorRoom> getAll(UUID location) {
        return tenantLocationFloorRoomRepository.getAllInLocation(location);
    }

    @Override
    public List<TenantLocationFloorRoom> getAllBetween(int roomStartNumber, int roomEndNumber, UUID location) {
        return tenantLocationFloorRoomRepository.findAllByLocationAndRoomNumberBetween(roomStartNumber, roomEndNumber, location);
    }

    @Override
    public Iterable<TenantLocationFloorRoom> search(Long floor, Integer name) {
        QTenantLocationFloorRoom qTenantLocationFloorRoom = QTenantLocationFloorRoom.tenantLocationFloorRoom;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qTenantLocationFloorRoom.tenantLocationFloor.id.eq(floor));

        if (name != null) {
            query.and(qTenantLocationFloorRoom.name.eq(name));
        }

        return tenantLocationFloorRoomRepository.findAll(query);
    }

}
