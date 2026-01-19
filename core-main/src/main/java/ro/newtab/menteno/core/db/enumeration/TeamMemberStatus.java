package ro.newtab.menteno.core.db.enumeration;

import lombok.Getter;

@Getter
public enum TeamMemberStatus {
    AVAILABLE(1),
    BUSY(2),
    INACTIVE(3);

    private final int value;

    TeamMemberStatus(int value) {
        this.value = value;
    }

}
