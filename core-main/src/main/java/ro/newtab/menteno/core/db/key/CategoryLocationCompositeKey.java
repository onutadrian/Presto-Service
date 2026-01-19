package ro.newtab.menteno.core.db.key;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.newtab.menteno.core.db.model.TenantCategory;
import ro.newtab.menteno.core.db.model.TenantLocation;

import java.io.Serializable;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Embeddable
public class CategoryLocationCompositeKey implements Serializable {
    @ManyToOne
    private TenantCategory tenantCategory;
    @ManyToOne
    private TenantLocation tenantLocation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoryLocationCompositeKey that = (CategoryLocationCompositeKey) o;
        return Objects.equals(tenantCategory, that.tenantCategory) && Objects.equals(tenantLocation, that.tenantLocation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tenantCategory, tenantLocation);
    }
}
