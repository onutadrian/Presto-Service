package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "TenantCategoryTranslation")
@Getter
@Setter
@ToString
public class TenantCategoryTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_category_id")
    private TenantCategory tenantCategory;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false)
    private String name;

}

