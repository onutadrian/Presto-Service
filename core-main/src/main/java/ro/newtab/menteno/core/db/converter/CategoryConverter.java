package ro.newtab.menteno.core.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ro.newtab.menteno.core.db.enumeration.Category;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;

import java.util.stream.Stream;

@Converter(autoApply = true)
public class CategoryConverter implements AttributeConverter<Category, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Category category) {
        if (category == null) {
            return null;
        }
        return category.getValue();
    }

    @Override
    public Category convertToEntityAttribute(Integer value) {
        if (value == null) {
            return null;
        }

        return Stream.of(Category.values())
                .filter(v -> v.getValue() == value)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
