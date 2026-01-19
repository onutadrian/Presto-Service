package ro.newtab.menteno.core.db.enumeration;

public enum SearchResponseType {
    TEAM(1),
    WORK_ORDER(2);

    private final int value;

    SearchResponseType(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }
}
