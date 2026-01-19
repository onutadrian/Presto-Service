package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.dto.TenantCategoryDTO;
import ro.newtab.menteno.core.dto.response.TenantCategorySearchResponse;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "tenant_category")
public class TenantCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column
    private boolean removable;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    private Tenant tenant;

    @OneToMany(mappedBy = "tenantCategory", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TenantCategoryTranslation> translations = new HashSet<>();

    public TenantCategoryDTO toDTO(String language) {
        TenantCategoryDTO tenantCategoryDTO = new TenantCategoryDTO();
        tenantCategoryDTO.setId(id);
        tenantCategoryDTO.setRemovable(removable);

        // Fetching the name based on language
        String translatedName = translations.stream()
                .filter(t -> t.getLanguage().equals(language))
                .findFirst()
                .map(TenantCategoryTranslation::getName)
                .orElse("N/A");

        tenantCategoryDTO.setName(translatedName);

        return tenantCategoryDTO;
    }

    public TenantCategorySearchResponse toSearchResponse(String language) {
        TenantCategorySearchResponse tenantCategorySearchResponse = new TenantCategorySearchResponse();
        tenantCategorySearchResponse.setId(id);

        String translatedName = translations.stream()
                .filter(t -> t.getLanguage().equals(language))
                .findFirst()
                .map(TenantCategoryTranslation::getName)
                .orElse("N/A");

        tenantCategorySearchResponse.setName(translatedName);

        return tenantCategorySearchResponse;
    }
}
