package ro.newtab.menteno.core.common.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.service.UserTenantLocationService;
import ro.newtab.menteno.core.db.repository.UserTenantLocationRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserTenantLocationServiceImpl implements UserTenantLocationService {

    private final UserTenantLocationRepository userTenantLocationRepository;

    @Override
    public void delete(UUID locationId, int categoryId) {
        userTenantLocationRepository.deleteAllByLocation_IdAndCategory_Id(locationId, categoryId);
    }

    @Override
    public boolean categoryInUse(int categoryId) {
        return userTenantLocationRepository.countAllByCategory_Id(categoryId) > 0;
    }
}
