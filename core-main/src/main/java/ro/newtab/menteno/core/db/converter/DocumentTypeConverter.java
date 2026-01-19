package ro.newtab.menteno.core.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ro.newtab.menteno.core.db.enumeration.DocumentTypeEnum;

import java.util.stream.Stream;

@Converter(autoApply = true)
public class DocumentTypeConverter implements AttributeConverter<DocumentTypeEnum, Integer> {
    @Override
    public Integer convertToDatabaseColumn(DocumentTypeEnum documentTypeEnum) {
        if (documentTypeEnum == null) {
            return null;
        }
        return documentTypeEnum.getValue();
    }

    @Override
    public DocumentTypeEnum convertToEntityAttribute(Integer value) {
        if (value == null) {
            return null;
        }

        return Stream.of(DocumentTypeEnum.values())
                .filter(v -> v.getValue() == value)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
