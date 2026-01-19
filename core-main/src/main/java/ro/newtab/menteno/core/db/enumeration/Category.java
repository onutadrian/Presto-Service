package ro.newtab.menteno.core.db.enumeration;

import lombok.Getter;

@Getter
public enum Category {
    ELECTRIC(1),
    CARPENTRY(2),
    HOUSEKEEPING(3),
    PLUMBING(4),
    WINDOWS(5);

    private final int value;

    Category(int value) {
        this.value = value;
    }

}
