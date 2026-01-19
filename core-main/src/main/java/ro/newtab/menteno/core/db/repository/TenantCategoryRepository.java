package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.TenantCategory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantCategoryRepository extends CrudRepository<TenantCategory, Integer>, QuerydslPredicateExecutor<Integer> {
    Optional<TenantCategory> findByIdAndTenant_Id(Integer id, UUID tenant_id);

    List<TenantCategory> findAllByTenant_Id(UUID tenant_id);
}
