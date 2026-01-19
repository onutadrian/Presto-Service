package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class WorkOrderStatsResponse {
    private short resolved;
    private short previousResolved;
    private Double resolvedPercent;

    private short late;
    private short previousLate;
    private Double latePercent;

    private short inProgress;
    private short previousInProgress;
    private Double inProgressPercent;

    private short waiting;
    private short previousWaiting;
    private Double waitingPercent;

}
