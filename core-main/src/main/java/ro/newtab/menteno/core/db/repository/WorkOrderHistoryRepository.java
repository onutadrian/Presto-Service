package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.WorkOrder;
import ro.newtab.menteno.core.db.model.WorkOrderHistory;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkOrderHistoryRepository extends CrudRepository<WorkOrderHistory, Long>, QuerydslPredicateExecutor<WorkOrderHistory> {
    @Query(value = "SELECT woh.* from work_order_history woh " +
            "LEFT JOIN work_order wo ON woh.work_order_id=wo.id " +
            "WHERE wo.status!=5 AND woh.status!=1 AND wo.tenant_id=?1 AND woh.creation_date BETWEEN ?2 AND ?3 AND wo.tenant_location_id=?4 ORDER BY woh.creation_date DESC LIMIT 10", nativeQuery = true)
    List<WorkOrderHistory> findLatest(UUID tenantId, LocalDateTime startDateTime, LocalDateTime endDateTime, UUID selectedLocation);

    @Query(value = "SELECT woh.* from work_order_history woh " +
            "LEFT JOIN work_order wo ON woh.work_order_id=wo.id " +
            "WHERE wo.status!=5 AND woh.status!=1 AND wo.tenant_id=?1 AND woh.creation_date BETWEEN ?2 AND ?3 AND wo.tenant_location_id=?4 AND wo.tenant_category_id=?5 ORDER BY woh.creation_date DESC LIMIT 10", nativeQuery = true)
    List<WorkOrderHistory> findLatestInCategory(UUID tenantId, LocalDateTime startDateTime, LocalDateTime endDateTime, UUID selectedLocation, Integer categoryId);

    @Query(value = "SELECT woh.* from work_order_history woh " +
            "LEFT JOIN work_order wo ON woh.work_order_id=wo.id " +
            "WHERE wo.status!=5 AND wo.tenant_id=?1 AND woh.modified_by=?2 ORDER BY woh.creation_date DESC LIMIT 5", nativeQuery = true)
    List<WorkOrderHistory> findLatestForUser(UUID tenantId, Long userId);

    Optional<WorkOrderHistory> findFirstByWorkOrderAndStatus(WorkOrder workOrder, WorkOrderStatus status);

    @Query(value = "SELECT COUNT(*) AS num_work_orders " +
            "FROM work_order_user wou " +
            "JOIN work_order wo ON wou.work_order_id = wo.id " +
            "WHERE wou.user_id = ?1 " +
            "  AND (wo.status = 3 OR wo.status = 5) " +
            "  AND wou.started_at IS NOT NULL " +
            "  AND wou.finished_at IS NULL", nativeQuery = true)
    int checkIfUserIsBusy(Long userId);
}
