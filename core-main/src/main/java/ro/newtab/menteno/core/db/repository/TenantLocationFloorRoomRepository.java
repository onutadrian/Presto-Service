package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;

import java.util.List;
import java.util.UUID;

public interface TenantLocationFloorRoomRepository extends CrudRepository<TenantLocationFloorRoom, Long>, QuerydslPredicateExecutor<TenantLocationFloorRoom> {
    @Query(value = "SELECT tenant_location_floor_room.* FROM tenant_location_floor_room " +
            "JOIN tenant_location_floor ON tenant_location_floor_room.tenant_location_floor_id = tenant_location_floor.id " +
            "WHERE tenant_location_floor.tenant_location_id = ?1", nativeQuery = true)
    List<TenantLocationFloorRoom> getAllInLocation(UUID location);

    @Query(value = "SELECT tlfr.* FROM tenant_location_floor_room as tlfr " +
            "JOIN tenant_location_floor ON tlfr.tenant_location_floor_id = tenant_location_floor.id " +
            "WHERE tlfr.name>=?1 AND tlfr.name<=?2 AND tenant_location_floor.tenant_location_id = ?3", nativeQuery = true)
    List<TenantLocationFloorRoom> findAllByLocationAndRoomNumberBetween(Integer name, Integer name2, UUID location);

    TenantLocationFloorRoom findByQrCode(String qrCode);
}
