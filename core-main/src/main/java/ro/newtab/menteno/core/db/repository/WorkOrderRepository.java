package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.db.model.WorkOrder;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;
import ro.newtab.menteno.core.db.projection.WorkOrderCalendarMonthProjection;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkOrderRepository extends CrudRepository<WorkOrder, Long>, QuerydslPredicateExecutor<WorkOrder> {
    Optional<WorkOrder> findByIdAndTenantId(Long id, UUID tenantId);

    List<WorkOrder> findAllByDescriptionIgnoreCaseContaining(String description);

    List<WorkOrder> findAllByStatusIn(Collection<WorkOrderStatus> status);

    @Query(value = "SELECT " +
            "DATE(creation_date) AS workOrderDate, " +
            "COUNT(*) AS workOrderCount " +
            "FROM " +
            "work_order_history " +
            "JOIN work_order ON work_order.id=work_order_history.work_order_id " +
            "WHERE " +
            "work_order_history.status = ?1 AND creation_date between ?2 AND ?3 AND work_order.tenant_location_id=?4 " +
            "GROUP BY " +
            "workOrderDate " +
            "ORDER BY " +
            "workOrderDate", nativeQuery = true)
    List<WorkOrderCalendarMonthProjection> getWorkOrderCalendarMonth(Integer status, LocalDateTime startDateTime, LocalDateTime endDateTime, UUID locationId);

    int countAllByStatus(WorkOrderStatus status);

    @Query(value = "SELECT " +
            "DATE(creation_date) AS workOrderDate, " +
            "COUNT(*) AS workOrderCount " +
            "FROM " +
            "work_order_history " +
            "JOIN work_order ON work_order.id=work_order_history.work_order_id " +
            "WHERE " +
            "work_order_history.status = ?1 AND tenant_category_id=?4 AND creation_date between ?2 AND ?3 AND work_order.tenant_location_id=?5" +
            "GROUP BY " +
            "workOrderDate " +
            "ORDER BY " +
            "workOrderDate", nativeQuery = true)
    List<WorkOrderCalendarMonthProjection> getWorkOrderCalendarMonthAndCategory(Integer status, LocalDateTime startDateTime, LocalDateTime endDateTime, Integer category, UUID selectedLocation);

    @Query(value = "SELECT " +
            "wo.* " +
            "FROM " +
            "work_order wo " +
            "JOIN " +
            "work_order_user wou ON wo.id = wou.work_order_id " +
            "WHERE " +
            "wou.user_id = ?1 " +
            "AND wo.last_modified >= CURRENT_DATE - INTERVAL '365 days'", nativeQuery = true)
    List<WorkOrder> getWorkOrdersForUser(Long userId);

    @Query(value = "SELECT " +
            "wo.* " +
            "FROM " +
            "work_order wo " +
            "JOIN " +
            "work_order_user wou ON wo.id = wou.work_order_id " +
            "WHERE " +
            "wou.user_id = ?1 " +
            "AND wo.last_modified >= CURRENT_DATE - INTERVAL '30 days' AND wo.tenant_location_id=?2", nativeQuery = true)
    List<WorkOrder> getWorkOrdersForUserInLocation(Long userId, UUID locationId);

    @Query(value = "SELECT * FROM work_order wo WHERE status=2 OR status=3 OR status=5 OR (status=4 AND last_modified BETWEEN ?1 AND ?2);", nativeQuery = true)
    List<WorkOrder> getWorkOrdersForStatisticsInStatus(LocalDateTime startDateTime, LocalDateTime endDateTime);

    @Query(value = "SELECT * FROM work_order wo WHERE tenant_id=?3 AND (status=2 OR status=3 OR status=5 OR (status=4 AND last_modified BETWEEN ?1 AND ?2));", nativeQuery = true)
    List<WorkOrder> getWorkOrdersForStatisticsInStatusAndTenant(LocalDateTime startDateTime, LocalDateTime endDateTime, UUID tenantId);

    @Modifying
    @Query(value = "UPDATE work_order " +
            "SET status = 5 " +
            "WHERE status = 2 " +
            "AND last_modified < CURRENT_TIMESTAMP - INTERVAL '24 hours'", nativeQuery = true)
    void setLateStatus();

    @Query(value = "SELECT work_order_id FROM work_order_user WHERE user_id=?1 AND started_at IS NOT NULL AND finished_at IS NULL;", nativeQuery = true)
    List<Long> countStartedWorkOrdersForUser(Long id);
}
