package ro.newtab.menteno.core.db.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;

import java.util.stream.Stream;

@Converter(autoApply = true)
public class TeamMemberStatusConverter implements AttributeConverter<TeamMemberStatus, Integer> {
    @Override
    public Integer convertToDatabaseColumn(TeamMemberStatus teamMemberStatus) {
        if (teamMemberStatus == null) {
            return null;
        }
        return teamMemberStatus.getValue();
    }

    @Override
    public TeamMemberStatus convertToEntityAttribute(Integer value) {
        if (value == null) {
            return null;
        }

        return Stream.of(TeamMemberStatus.values())
                .filter(v -> v.getValue() == value)
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
