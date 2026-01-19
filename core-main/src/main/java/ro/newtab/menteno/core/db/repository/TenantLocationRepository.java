package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.Tenant;
import ro.newtab.menteno.core.db.model.TenantLocation;

import java.util.Optional;
import java.util.UUID;

public interface TenantLocationRepository extends CrudRepository<TenantLocation, UUID>, QuerydslPredicateExecutor<UUID> {
    Optional<TenantLocation> findByIdAndTenant(UUID id, Tenant tenant);
}
