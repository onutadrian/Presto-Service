package ro.newtab.menteno.core.db.enumeration;

import lombok.Getter;

@Getter
public enum DocumentTypeEnum {
    QRS(1),
    REPORT(2);

    private final int value;

    DocumentTypeEnum(int value) {
        this.value = value;
    }

}
