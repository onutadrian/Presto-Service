package ro.newtab.menteno.core.common.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.TenantCategoryService;
import ro.newtab.menteno.core.db.model.TenantCategory;
import ro.newtab.menteno.core.db.model.TenantCategoryTranslation;
import ro.newtab.menteno.core.db.model.TenantLocationCategory;
import ro.newtab.menteno.core.db.repository.TenantCategoryRepository;
import ro.newtab.menteno.core.db.repository.TenantLocationCategoryRepository;
import ro.newtab.menteno.core.dto.response.TenantCategoryListResponse;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class TenantCategoryServiceImpl implements TenantCategoryService {

    private final TenantCategoryRepository tenantCategoryRepository;
    private final TenantLocationCategoryRepository tenantLocationCategoryRepository;

    @Override
    public TenantCategory findById(Integer id) throws EntityNotFoundException {
        return tenantCategoryRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public TenantCategory findByIdAndTenant(Integer id, UUID tenantId) throws EntityNotFoundException {
        return tenantCategoryRepository.findByIdAndTenant_Id(id, tenantId).orElseThrow(() -> new EntityNotFoundException("Entity not found"));
    }

    @Override
    public TenantLocationCategory findByIdAndLocation(UUID locationId, Integer categoryId) {
        return tenantLocationCategoryRepository.findById_TenantLocation_IdAndId_TenantCategory_id(locationId, categoryId);
    }

    @Override
    public Iterable<TenantCategory> saveAll(List<TenantCategory> tenantCategories) {
        return tenantCategoryRepository.saveAll(tenantCategories);
    }

    @Override
    public TenantCategory create(TenantCategory tenantCategory) {
        return tenantCategoryRepository.save(tenantCategory);
    }

    @Override
    public void update(TenantCategory tenantCategory) {
        tenantCategoryRepository.save(tenantCategory);
    }

    @Override
    public void delete(TenantCategory tenantCategory) {
        tenantCategoryRepository.delete(tenantCategory);
    }

    @Override
    public Iterable<TenantCategory> findAllById(Set<Integer> ids) {
        return tenantCategoryRepository.findAllById(ids);
    }

    @Override
    public List<TenantCategory> listAll(UUID tenantId) {
        return tenantCategoryRepository.findAllByTenant_Id(tenantId);
    }

    @Transactional
    public void updateCategoriesTranslations(List<TenantCategoryListResponse> responses) {
        responses.forEach(this::updateCategoryTranslations);
    }

    private void updateCategoryTranslations(TenantCategoryListResponse response) {
        TenantCategory category = tenantCategoryRepository.findById(response.getId())
                .orElseThrow(() -> new IllegalStateException("Category not found: ID " + response.getId()));

        updateTranslations(category, response.getName());
        tenantCategoryRepository.save(category);
    }

    private void updateTranslations(TenantCategory category, Map<String, String> names) {
        Map<String, TenantCategoryTranslation> existingTranslations = category.getTranslations().stream()
                .collect(Collectors.toMap(TenantCategoryTranslation::getLanguage, Function.identity()));

        names.forEach((language, newName) -> {
            TenantCategoryTranslation translation = existingTranslations.computeIfAbsent(language, lang -> {
                TenantCategoryTranslation newTranslation = new TenantCategoryTranslation();
                newTranslation.setTenantCategory(category);
                newTranslation.setLanguage(lang);
                category.getTranslations().add(newTranslation);
                return newTranslation;
            });
            translation.setName(newName);
        });
    }
}
