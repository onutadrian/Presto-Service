package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.db.model.TenantLocationCategory;

import java.util.List;
import java.util.UUID;

public interface TenantLocationCategoryService {
    List<TenantLocationCategory> search(UUID location);

    TenantLocationCategory find(UUID location, int category);

    TenantLocationCategory create(TenantLocationCategory tenantLocationCategory);

    void remove(TenantLocationCategory tenantLocationCategory);
}
