package ro.newtab.menteno.core.common.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.projection.WorkOrderCalendarMonthProjection;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkOrderService {
    WorkOrder save(WorkOrder workOrder);

    void update(WorkOrder workOrder);

    void updateAll(List<WorkOrder> workOrders);

    void delete(WorkOrder workOrder);

    void deleteAll(List<WorkOrder> workOrders);

    void clearUsers(WorkOrder workOrder);

    Page<WorkOrder> getAll(UUID tenantId, String description, WorkOrderStatus status, WorkOrderPriority priority, UUID selectedLocation, List<Long> users, List<Integer> category, Pageable pageable);

    Page<WorkOrder> getAll(UUID tenantId, String description, WorkOrderStatus status, WorkOrderPriority priority, UUID selectedLocation, User user, Pageable pageable);

    WorkOrder findByIdAndTenant(Long id, UUID tenantId) throws EntityNotFoundException;

    List<WorkOrder> findByDescription(String query);

    Iterable<WorkOrder> findByStatusListCategoryAndDateAndTenant(List<WorkOrderStatus> statusList, Integer category, LocalDate date, UUID tenantId, UUID selectedLocation);

    Iterable<WorkOrder> findByCategoryAndInterval(UUID tenantId, Integer category, LocalDateTime startDate, LocalDateTime endDate, WorkOrderPriority priority, UUID selectedLocation);

    Iterable<WorkOrder> findByStatusCategoryAndDateAndTenant(WorkOrderStatus status, Integer category, LocalDate date, UUID tenantId, UUID selectedLocation);

    List<WorkOrderHistory> findLatestWork(UUID tenantId, LocalDate date, UUID selectedLocation, Integer categoryId);

    List<WorkOrderHistory> findLatestWorkForUser(UUID tenantId, Long userId);

    Optional<WorkOrderHistory> findStartOfWork(WorkOrder workOrder);

    Optional<WorkOrderPhoto> findWorkOrderPhoto(Long id);

    List<WorkOrderCalendarMonthProjection> getWorkOrderCalendarMonth(LocalDateTime startDateTime, LocalDateTime endDateTime, Integer category, UUID selectedLocation);

    List<WorkOrder> findWorkOrderForUser(Long userId);

    List<WorkOrder> findWorkOrderForUserInLocation(Long userId, UUID locationId);

    Iterable<WorkOrder> getAllInPeriodAndLocation(LocalDate startDate, LocalDate endDate, UUID tenantId, List<Long> users, List<Integer> categories, UUID locationId);

    int getCount(WorkOrderStatus status);

    List<Long> getStartedWorkOrderIdForUser(Long id);

    void checkLateWorkOrders();
}
