package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.key.WorkOrderUserCompositeKey;
import ro.newtab.menteno.core.db.model.WorkOrder;
import ro.newtab.menteno.core.db.model.WorkOrderUser;

public interface WorkOrderUserRepository extends CrudRepository<WorkOrderUser, WorkOrderUserCompositeKey>, QuerydslPredicateExecutor<WorkOrderUser> {
    void deleteAllById_WorkOrder(WorkOrder workOrder);

    @Query(value = "SELECT COUNT(wu) FROM work_order_user wu " +
            "JOIN work_order wo ON wo.id=wu.work_order_id " +
            "WHERE wu.user_id = ?1 " +
            "AND wo.status IN (2,3,5) AND wu.finished_at is NULL", nativeQuery = true)
    int findOngoingWorkOrdersForUser(Long userId);
}
