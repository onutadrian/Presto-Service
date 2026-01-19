package ro.newtab.menteno.core.db.model;

import lombok.Getter;

@Getter
public enum WorkOrderStatus {
    NEW(1),
    ASSIGNED(2),
    STARTED(3),
    RESOLVED(4),
    LATE(5);

    private final int value;

    WorkOrderStatus(int value) {
        this.value = value;
    }

}
