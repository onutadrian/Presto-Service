package ro.newtab.menteno.core.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ro.newtab.menteno.core.db.model.WorkOrderPriority;

import java.util.stream.Stream;

@Converter(autoApply = true)
public class WorkOrderPriorityConverter implements AttributeConverter<WorkOrderPriority, Integer> {
    @Override
    public Integer convertToDatabaseColumn(WorkOrderPriority workOrderPriority) {
        if (workOrderPriority == null) {
            return null;
        }
        return workOrderPriority.getValue();
    }

    @Override
    public WorkOrderPriority convertToEntityAttribute(Integer value) {
        if (value == null) {
            return null;
        }

        return Stream.of(WorkOrderPriority.values())
                .filter(v -> v.getValue() == value)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
