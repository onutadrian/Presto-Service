package ro.newtab.menteno.core.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.newtab.menteno.core.common.service.WorkOrderService;

@Log4j2
@Component
@RequiredArgsConstructor
public class SetLateWorkOrdersStatusTask {
    private final WorkOrderService workOrderService;

    @Scheduled(cron = "0 59,29 * * * *")
    public void executeTask() {
        log.info("Checking late work orders");
        workOrderService.checkLateWorkOrders();
    }
}
