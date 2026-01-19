package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.db.model.WorkOrderStatistic;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public interface WorkOrderStatisticsService {
    Iterable<WorkOrderStatistic> retrieveStatisticsForDateTimeLocation(LocalDate date, LocalTime time, UUID location, Integer category);

    void saveStatistics(UUID tenantId);

    Iterable<WorkOrderStatistic> retrieveStatisticsForDate(LocalDate date, UUID location, Integer category);
}
