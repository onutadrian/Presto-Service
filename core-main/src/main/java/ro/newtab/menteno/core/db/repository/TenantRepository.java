package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.Tenant;

import java.util.UUID;

public interface TenantRepository extends CrudRepository<Tenant, UUID>, QuerydslPredicateExecutor<Tenant> {
    @Query(value = "SELECT COUNT(tlf.id) AS room_count " +
            "FROM tenant t " +
            "JOIN tenant_location tl ON t.id = tl.tenant_id " +
            "JOIN tenant_location_floor tlf ON tl.id = tlf.tenant_location_id " +
            "JOIN tenant_location_floor_room tlfr ON tlf.id = tlfr.tenant_location_floor_id " +
            "WHERE t.id = ?1", nativeQuery = true)
    int countRooms(UUID id);
}
