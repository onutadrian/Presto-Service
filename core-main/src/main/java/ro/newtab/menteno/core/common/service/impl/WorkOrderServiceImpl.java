package ro.newtab.menteno.core.common.service.impl;

import com.querydsl.core.BooleanBuilder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.WorkOrderService;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.projection.WorkOrderCalendarMonthProjection;
import ro.newtab.menteno.core.db.repository.WorkOrderHistoryRepository;
import ro.newtab.menteno.core.db.repository.WorkOrderPhotoRepository;
import ro.newtab.menteno.core.db.repository.WorkOrderRepository;
import ro.newtab.menteno.core.db.repository.WorkOrderUserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderHistoryRepository workOrderHistoryRepository;
    private final WorkOrderPhotoRepository workOrderPhotoRepository;
    private final WorkOrderUserRepository workOrderUserRepository;

    @Override
    public WorkOrder save(WorkOrder workOrder) {
        return workOrderRepository.save(workOrder);
    }

    @Override
    public void update(WorkOrder workOrder) {
        workOrderRepository.save(workOrder);
    }

    @Override
    public void updateAll(List<WorkOrder> workOrders) {
        workOrderRepository.saveAll(workOrders);
    }

    @Override
    public void delete(WorkOrder workOrder) {
        workOrderRepository.delete(workOrder);
    }

    @Override
    public void deleteAll(List<WorkOrder> workOrders) {
        workOrderRepository.deleteAll(workOrders);
    }

    @Override
    public void clearUsers(WorkOrder workOrder) {
        workOrderUserRepository.deleteAllById_WorkOrder(workOrder);
    }

    @Override
    public Page<WorkOrder> getAll(UUID tenantId, String description, WorkOrderStatus status, WorkOrderPriority priority, UUID selectedLocation, List<Long> users, List<Integer> categories, Pageable pageable) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrder.tenantId.eq(tenantId));
        query.and(qWorkOrder.location.eq(selectedLocation));

        if (description != null) {
            query.and(qWorkOrder.description.containsIgnoreCase(description));
        }
        if (categories != null) {
            query.and(qWorkOrder.category.id.in(categories));
        }
        if (users != null) {
            query.and(qWorkOrder.workOrderUsers.any().id.user.id.in(users));
        }
        if (priority != null) {
            query.and(qWorkOrder.priority.eq(priority));
        }
        if (status != null) {
            query.and(qWorkOrder.status.eq(status));
        }

        return workOrderRepository.findAll(query, pageable);
    }

    @Override
    public Page<WorkOrder> getAll(UUID tenantId, String description, WorkOrderStatus status, WorkOrderPriority priority, UUID selectedLocation, User user, Pageable pageable) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrder.tenantId.eq(tenantId));
        if (selectedLocation != null) {
            query.and(qWorkOrder.location.eq(selectedLocation));
        }

        if (description != null) {
            query.and(qWorkOrder.description.containsIgnoreCase(description));
        }
        if (user != null) {
            query.and(qWorkOrder.workOrderUsers.any().id.user.eq(user));
        }
        if (priority != null) {
            query.and(qWorkOrder.priority.eq(priority));
        }
        if (status != null) {
            BooleanBuilder statusCondition = new BooleanBuilder();
            if (status.equals(WorkOrderStatus.ASSIGNED)) {
                statusCondition.or(qWorkOrder.status.eq(WorkOrderStatus.ASSIGNED))
                        .or(qWorkOrder.status.eq(WorkOrderStatus.LATE));
            } else {
                statusCondition.or(qWorkOrder.status.eq(status));
            }
            query.and(statusCondition);
        }

        return workOrderRepository.findAll(query, pageable);
    }

    @Override
    public WorkOrder findByIdAndTenant(Long id, UUID tenantId) throws EntityNotFoundException {
        return workOrderRepository.findByIdAndTenantId(id, tenantId).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public List<WorkOrder> findByDescription(String query) {
        return workOrderRepository.findAllByDescriptionIgnoreCaseContaining(query);
    }

    @Override
    public Iterable<WorkOrder> findByStatusListCategoryAndDateAndTenant(List<WorkOrderStatus> statusList, Integer category, LocalDate date, UUID tenantId, UUID selectedLocation) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        if (category != null) {
            query.and(qWorkOrder.category.id.eq(category));
        }
        query.and(qWorkOrder.tenantId.eq(tenantId));
        query.and(qWorkOrder.status.in(statusList));
        query.and(qWorkOrder.location.eq(selectedLocation));
        return workOrderRepository.findAll(query);
    }

    @Override
    public Iterable<WorkOrder> findByCategoryAndInterval(UUID tenantId, Integer category, LocalDateTime startDate, LocalDateTime endDate, WorkOrderPriority priority, UUID selectedLocation) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        if (category != null) {
            query.and(qWorkOrder.category.id.eq(category));
        }
        if (priority != null) {
            query.and(qWorkOrder.priority.eq(priority));
        }
        query.and(qWorkOrder.tenantId.eq(tenantId));
        query.and(qWorkOrder.location.eq(selectedLocation));
        query.and(qWorkOrder.lastModified.between(startDate, endDate));
        return workOrderRepository.findAll(query);
    }

    @Override
    public Iterable<WorkOrder> findByStatusCategoryAndDateAndTenant(WorkOrderStatus status, Integer category, LocalDate date, UUID tenantId, UUID selectedLocation) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrder.tenantId.eq(tenantId));
        if (category != null) {
            query.and(qWorkOrder.category.id.eq(category));
        }

        query.and(qWorkOrder.status.eq(status));
        query.and(qWorkOrder.location.eq(selectedLocation));
        if (status.equals(WorkOrderStatus.RESOLVED)) {
            query.and(qWorkOrder.lastModified.between(date.atStartOfDay(), date.atTime(23, 59, 59, 999_999_999)));
        }
        return workOrderRepository.findAll(query);
    }

    @Override
    public List<WorkOrderHistory> findLatestWork(UUID tenantId, LocalDate date, UUID selectedLocation, Integer categoryId) {
        if (categoryId != null) {
            return workOrderHistoryRepository.findLatestInCategory(tenantId, date.atStartOfDay(), date.atTime(23, 59, 59, 999_999_999), selectedLocation, categoryId);
        } else {
            return workOrderHistoryRepository.findLatest(tenantId, date.atStartOfDay(), date.atTime(23, 59, 59, 999_999_999), selectedLocation);
        }
    }

    @Override
    public List<WorkOrderHistory> findLatestWorkForUser(UUID tenantId, Long userId) {
        return workOrderHistoryRepository.findLatestForUser(tenantId, userId);
    }

    @Override
    public Optional<WorkOrderHistory> findStartOfWork(WorkOrder workOrder) {
        return workOrderHistoryRepository.findFirstByWorkOrderAndStatus(workOrder, WorkOrderStatus.STARTED);
    }

    @Override
    public Optional<WorkOrderPhoto> findWorkOrderPhoto(Long id) {
        return workOrderPhotoRepository.findById(id);
    }

    @Override
    public List<WorkOrderCalendarMonthProjection> getWorkOrderCalendarMonth(LocalDateTime startDateTime, LocalDateTime endDateTime, Integer category, UUID selectedLocation) {
        if (category != null) {
            return workOrderRepository.getWorkOrderCalendarMonthAndCategory(WorkOrderStatus.ASSIGNED.getValue(), startDateTime, endDateTime, category, selectedLocation);
        } else {
            return workOrderRepository.getWorkOrderCalendarMonth(WorkOrderStatus.ASSIGNED.getValue(), startDateTime, endDateTime, selectedLocation);
        }
    }

    @Override
    public List<WorkOrder> findWorkOrderForUser(Long userId) {
        return workOrderRepository.getWorkOrdersForUser(userId);
    }

    @Override
    public List<WorkOrder> findWorkOrderForUserInLocation(Long userId, UUID locationId) {
        return workOrderRepository.getWorkOrdersForUserInLocation(userId, locationId);
    }

    @Override
    public Iterable<WorkOrder> getAllInPeriodAndLocation(LocalDate startDate, LocalDate endDate, UUID tenantId, List<Long> users, List<Integer> categories, UUID locationId) {
        QWorkOrder qWorkOrder = QWorkOrder.workOrder;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrder.lastModified.between(startDate.atStartOfDay(), endDate.atTime(23, 59, 59, 999_999_999)));
        query.and(qWorkOrder.status.eq(WorkOrderStatus.RESOLVED));
        query.and(qWorkOrder.tenantId.eq(tenantId));
        query.and(qWorkOrder.location.eq(locationId));

        if (users != null && !users.isEmpty()) {
            query.and(qWorkOrder.workOrderUsers.any().id.user.id.in(users));
        }

        if (categories != null && !categories.isEmpty()) {
            query.and(qWorkOrder.category.id.in(categories));
        }

        return workOrderRepository.findAll(query);
    }

    @Override
    public int getCount(WorkOrderStatus status) {
        return workOrderRepository.countAllByStatus(status);
    }

    @Override
    public List<Long> getStartedWorkOrderIdForUser(Long id) {
        return workOrderRepository.countStartedWorkOrdersForUser(id);
    }

    @Override
    @Transactional
    public void checkLateWorkOrders() {
        workOrderRepository.setLateStatus();
    }
}
