package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.model.TenantCategory;
import ro.newtab.menteno.core.db.model.TenantLocationCategory;
import ro.newtab.menteno.core.dto.response.TenantCategoryListResponse;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface TenantCategoryService {
    TenantCategory findById(Integer id) throws EntityNotFoundException;

    TenantCategory findByIdAndTenant(Integer id, UUID tenantId) throws EntityNotFoundException;

    TenantLocationCategory findByIdAndLocation(UUID locationId, Integer categoryId) throws EntityNotFoundException;

    Iterable<TenantCategory> saveAll(List<TenantCategory> tenantCategories);

    TenantCategory create(TenantCategory tenantCategory);

    void update(TenantCategory tenantCategory);

    void delete(TenantCategory tenantCategory);

    Iterable<TenantCategory> findAllById(Set<Integer> ids);

    List<TenantCategory> listAll(UUID tenantId);

    void updateCategoriesTranslations(List<TenantCategoryListResponse> responses);

}
