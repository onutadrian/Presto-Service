package ro.newtab.menteno.core.db.model;

public enum WorkOrderPriority {
    NORMAL(1),
    URGENT(2);

    private final int value;

    WorkOrderPriority(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }
}
