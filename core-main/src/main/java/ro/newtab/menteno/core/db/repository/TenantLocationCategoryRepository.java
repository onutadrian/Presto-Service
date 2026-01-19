package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.TenantLocationCategory;

import java.util.List;
import java.util.UUID;

public interface TenantLocationCategoryRepository extends CrudRepository<TenantLocationCategory, Integer>, QuerydslPredicateExecutor<TenantLocationCategory> {
    List<TenantLocationCategory> findById_TenantLocation_IdOrderByIdAsc(UUID locationId);

    TenantLocationCategory findById_TenantLocation_IdAndId_TenantCategory_id(UUID locationId, Integer categoryId);
}
