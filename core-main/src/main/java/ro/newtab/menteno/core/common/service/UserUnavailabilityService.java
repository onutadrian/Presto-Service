package ro.newtab.menteno.core.common.service;

import ro.newtab.menteno.core.db.model.UserUnavailability;

import java.util.Optional;

public interface UserUnavailabilityService {
    void delete(UserUnavailability unavailability);

    Optional<UserUnavailability> findByIdAndUserId(Long id, Long userId);
}
