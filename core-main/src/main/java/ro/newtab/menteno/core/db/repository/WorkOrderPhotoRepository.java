package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.WorkOrderPhoto;

public interface WorkOrderPhotoRepository extends CrudRepository<WorkOrderPhoto, Long>, QuerydslPredicateExecutor<WorkOrderPhoto> {
}
