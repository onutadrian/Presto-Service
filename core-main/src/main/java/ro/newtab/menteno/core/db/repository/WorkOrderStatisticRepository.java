package ro.newtab.menteno.core.db.repository;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.WorkOrderStatistic;

public interface WorkOrderStatisticRepository extends CrudRepository<WorkOrderStatistic, Long>, QuerydslPredicateExecutor<WorkOrderStatistic> {
}
