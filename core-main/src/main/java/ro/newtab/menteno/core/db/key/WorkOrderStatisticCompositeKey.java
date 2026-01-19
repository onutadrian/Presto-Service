package ro.newtab.menteno.core.db.key;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Embeddable
public class WorkOrderStatisticCompositeKey implements Serializable {
    private LocalDate captureDate;
    private LocalTime captureTime;
    private UUID tenantLocationId;
    private Integer tenantCategoryId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkOrderStatisticCompositeKey that = (WorkOrderStatisticCompositeKey) o;
        return Objects.equals(tenantCategoryId, that.tenantCategoryId) && Objects.equals(tenantLocationId, that.tenantLocationId) && Objects.equals(captureDate, that.captureDate) && Objects.equals(captureTime, that.captureTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantCategoryId, tenantLocationId, captureDate, captureTime);
    }
}
