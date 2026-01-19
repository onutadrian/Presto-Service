package ro.newtab.menteno.core.common.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.service.TenantLocationCategoryService;
import ro.newtab.menteno.core.db.model.TenantLocationCategory;
import ro.newtab.menteno.core.db.repository.TenantLocationCategoryRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantLocationCategoryServiceImpl implements TenantLocationCategoryService {

    private final TenantLocationCategoryRepository tenantLocationCategoryRepository;

    @Override
    public List<TenantLocationCategory> search(UUID locationId) {
        return tenantLocationCategoryRepository.findById_TenantLocation_IdOrderByIdAsc(locationId);
    }

    @Override
    public TenantLocationCategory find(UUID locationId, int categoryId) {
        return tenantLocationCategoryRepository.findById_TenantLocation_IdAndId_TenantCategory_id(locationId, categoryId);
    }

    @Override
    public TenantLocationCategory create(TenantLocationCategory tenantLocationCategory) {
        return tenantLocationCategoryRepository.save(tenantLocationCategory);
    }

    @Override
    public void remove(TenantLocationCategory tenantLocationCategory) {
        tenantLocationCategoryRepository.delete(tenantLocationCategory);
    }

}
