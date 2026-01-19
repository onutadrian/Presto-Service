package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.UserTenantLocation;

import java.util.UUID;

public interface UserTenantLocationRepository extends CrudRepository<UserTenantLocation, Long>, QuerydslPredicateExecutor<Long> {
   void deleteAllByLocation_IdAndCategory_Id(UUID locationId, Integer categoryId);

   int countAllByCategory_Id(int categoryId);
}
