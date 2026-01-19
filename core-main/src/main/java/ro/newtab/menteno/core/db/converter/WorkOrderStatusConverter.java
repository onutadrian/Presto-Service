package ro.newtab.menteno.core.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

import java.util.stream.Stream;

@Converter(autoApply = true)
public class WorkOrderStatusConverter implements AttributeConverter<WorkOrderStatus, Integer> {
    @Override
    public Integer convertToDatabaseColumn(WorkOrderStatus workOrderStatus) {
        if (workOrderStatus == null) {
            return null;
        }
        return workOrderStatus.getValue();
    }

    @Override
    public WorkOrderStatus convertToEntityAttribute(Integer value) {
        if (value == null) {
            return null;
        }

        return Stream.of(WorkOrderStatus.values())
                .filter(v -> v.getValue() == value)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
