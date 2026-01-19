package ro.newtab.menteno.core.db.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.db.key.CategoryLocationCompositeKey;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant_location_category")
public class TenantLocationCategory {
    @EmbeddedId
    private CategoryLocationCompositeKey id;
}
