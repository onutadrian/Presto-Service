package ro.newtab.menteno.core.common.service.impl;

import com.querydsl.core.BooleanBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.service.WorkOrderStatisticsService;
import ro.newtab.menteno.core.db.key.WorkOrderStatisticCompositeKey;
import ro.newtab.menteno.core.db.model.*;
import ro.newtab.menteno.core.db.repository.WorkOrderRepository;
import ro.newtab.menteno.core.db.repository.WorkOrderStatisticRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkOrderStatisticsServiceImpl implements WorkOrderStatisticsService {

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderStatisticRepository workOrderStatisticRepository;

    private static List<WorkOrderCounts> calculateCounts(List<WorkOrder> workOrders) {
        Map<UUID, Map<TenantCategory, List<WorkOrder>>> groupedByLocationAndCategory = workOrders.stream()
                .collect(Collectors.groupingBy(WorkOrder::getLocation,
                        Collectors.groupingBy(WorkOrder::getCategory)));

        return groupedByLocationAndCategory.entrySet().stream()
                .flatMap(entry -> {
                    UUID location = entry.getKey();
                    return entry.getValue().entrySet().stream()
                            .map(categoryEntry -> {
                                TenantCategory category = categoryEntry.getKey();
                                List<WorkOrder> categoryWorkOrders = categoryEntry.getValue();
                                return new WorkOrderCounts(location, category, categoryWorkOrders);
                            });
                })
                .collect(Collectors.toList());
    }

    @Override
    public Iterable<WorkOrderStatistic> retrieveStatisticsForDateTimeLocation(LocalDate date, LocalTime time, UUID location, Integer category) {
        QWorkOrderStatistic qWorkOrderStatistic = QWorkOrderStatistic.workOrderStatistic;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrderStatistic.id.captureDate.eq(date));
        query.and(qWorkOrderStatistic.id.captureTime.eq(time));
        query.and(qWorkOrderStatistic.id.tenantLocationId.eq(location));

        if (category != null) {
            query.and(qWorkOrderStatistic.id.tenantCategoryId.eq(category));
        }

        return workOrderStatisticRepository.findAll(query);
    }

    @Override
    public void saveStatistics(UUID tenantId) {
        LocalDateTime dateTime = LocalDateTime.now();
        List<WorkOrder> workOrders;
        if (tenantId != null) {
            workOrders = workOrderRepository.getWorkOrdersForStatisticsInStatusAndTenant(dateTime.toLocalDate().atStartOfDay(), dateTime.toLocalDate().atTime(23, 59, 59, 999_999_999), tenantId);
        } else {
            workOrders = workOrderRepository.getWorkOrdersForStatisticsInStatus(dateTime.toLocalDate().atStartOfDay(), dateTime.toLocalDate().atTime(23, 59, 59, 999_999_999));
        }

        List<WorkOrderCounts> countsList = calculateCounts(workOrders);
        List<WorkOrderStatistic> statistics = new ArrayList<>();

        for (WorkOrderCounts counts : countsList) {
            WorkOrderStatistic workOrderStatistic = new WorkOrderStatistic();
            WorkOrderStatisticCompositeKey id = new WorkOrderStatisticCompositeKey();
            id.setCaptureDate(dateTime.toLocalDate());
            id.setCaptureTime(dateTime.toLocalTime().withMinute(0).withSecond(0).withNano(0));
            id.setTenantCategoryId(counts.getCategory().getId());
            id.setTenantLocationId(counts.getLocationId());
            workOrderStatistic.setId(id);
            workOrderStatistic.setPriorityUrgent((short) counts.getPriorityUrgent());
            workOrderStatistic.setPriorityNormal((short) counts.getPriorityNormal());
            workOrderStatistic.setStatusLate((short) counts.getStatusLate());
            workOrderStatistic.setStatusResolved((short) counts.getStatusResolved());
            workOrderStatistic.setStatusAssigned((short) counts.getStatusAssigned());
            workOrderStatistic.setStatusStarted((short) counts.getStatusStarted());

            statistics.add(workOrderStatistic);
        }

        workOrderStatisticRepository.saveAll(statistics);
    }

    @Override
    public Iterable<WorkOrderStatistic> retrieveStatisticsForDate(LocalDate date, UUID location, Integer category) {
        QWorkOrderStatistic qWorkOrderStatistic = QWorkOrderStatistic.workOrderStatistic;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qWorkOrderStatistic.id.captureDate.eq(date));
        query.and(qWorkOrderStatistic.id.tenantLocationId.eq(location));

        if (category != null) {
            query.and(qWorkOrderStatistic.id.tenantCategoryId.eq(category));
        }

        return workOrderStatisticRepository.findAll(query);
    }

    @Getter
    static class WorkOrderCounts {
        private final UUID locationId;
        private final TenantCategory category;
        private final long statusAssigned;
        private final long statusStarted;
        private final long statusResolved;
        private final long statusLate;
        private final long priorityNormal;
        private final long priorityUrgent;


        public WorkOrderCounts(UUID locationId, TenantCategory category, List<WorkOrder> workOrders) {
            this.locationId = locationId;
            this.category = category;

            this.statusAssigned = workOrders.stream().filter(w -> WorkOrderStatus.ASSIGNED.equals(w.getStatus())).count();
            this.statusStarted = workOrders.stream().filter(w -> WorkOrderStatus.STARTED.equals(w.getStatus())).count();
            this.statusResolved = workOrders.stream().filter(w -> WorkOrderStatus.RESOLVED.equals(w.getStatus())).count();
            this.statusLate = workOrders.stream().filter(w -> WorkOrderStatus.LATE.equals(w.getStatus())).count();
            this.priorityNormal = workOrders.stream().filter(w -> WorkOrderPriority.NORMAL.equals(w.getPriority())).count();
            this.priorityUrgent = workOrders.stream().filter(w -> WorkOrderPriority.URGENT.equals(w.getPriority())).count();
        }

    }
}
