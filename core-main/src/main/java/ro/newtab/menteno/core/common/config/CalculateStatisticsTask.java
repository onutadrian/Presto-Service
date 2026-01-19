package ro.newtab.menteno.core.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.newtab.menteno.core.common.service.WorkOrderStatisticsService;

@Log4j2
@Component
@RequiredArgsConstructor
public class CalculateStatisticsTask {
    private final WorkOrderStatisticsService workOrderStatisticsService;

    @Scheduled(cron = "10 0 * * * ?")
    public void executeTask() {
        log.info("Calculating and saving statistics");
        workOrderStatisticsService.saveStatistics(null);
    }
}
