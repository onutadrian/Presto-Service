package ro.newtab.menteno.core.common.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.service.UserUnavailabilityService;
import ro.newtab.menteno.core.db.model.UserUnavailability;
import ro.newtab.menteno.core.db.repository.UserUnavailabilityRepository;

import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserUnavailabilityServiceImpl implements UserUnavailabilityService {

    private final UserUnavailabilityRepository userUnavailabilityRepository;

    @Override
    public void delete(UserUnavailability unavailability) {
        userUnavailabilityRepository.delete(unavailability);
    }

    @Override
    public Optional<UserUnavailability> findByIdAndUserId(Long id, Long userId) {
        return userUnavailabilityRepository.findByIdAndUser_Id(id, userId);
    }
}
