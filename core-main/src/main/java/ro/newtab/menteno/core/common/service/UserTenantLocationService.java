package ro.newtab.menteno.core.common.service;

import java.util.UUID;

public interface UserTenantLocationService {
    void delete(UUID locationId, int categoryId);

    boolean categoryInUse(int categoryId);
}
