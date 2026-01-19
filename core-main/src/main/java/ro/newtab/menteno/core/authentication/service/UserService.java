package ro.newtab.menteno.core.authentication.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ro.newtab.menteno.core.authentication.dto.UserDTO;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.UserTenantLocation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
    User find(String username);

    Optional<User> findByIdAndTenant(Long id, UUID tenantId);

    void update(User user);

    void updateAll(List<User> users);

    void delete(User user);

    void softDelete(User user);

    User registerNewAccount(UserDTO user) throws EntityNotFoundException, BadRequestException;

    Page<User> getAll(UUID tenantId, String name, Pageable pageable);

    Page<User> getAllInLocation(UUID tenantId, UUID selectedLocation, String name, Pageable pageable);

    Iterable<User> getAll(UUID tenantId);

    List<User> getRandomUsers(UUID tenantId, int limit);

    List<User> getRandomUsersInLocation(UUID tenantId, int limit, UUID locationId, Integer categoryId);

    List<User> getAllByTenantAndRole(UUID tenantId);

    List<User> getAllByTenant(UUID tenantId);

    void createVerificationTokenFor(User user, String token);

    boolean emailExists(final String email);

    TeamMemberStatus getStatus(User user);

    UserTenantLocation getUserTenantLocation(UUID location);

    Iterable<User> search(Integer categoryId, String name, UUID tenantId);

    Iterable<User> filter(List<Integer> categories, String name, UUID tenantId);

    Iterable<User> getUsersByIds(List<Long> userIds);
}
