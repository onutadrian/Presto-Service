package ro.newtab.menteno.core.authentication.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.CrudRepository;
import ro.newtab.menteno.core.authentication.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends CrudRepository<User, Long>, QuerydslPredicateExecutor<User> {
    User findByEmailIgnoreCase(String email);

    Optional<User> findByIdAndTenantIdAndDeleted(Long id, UUID tenantId, boolean deleted);

    Page<User> findAllByTenantId(UUID tenantId, Pageable pageable);

    @Query(value = "SELECT users.* FROM users " +
            "LEFT JOIN user_role ON users.id = user_role.user_id " +
            "LEFT JOIN role ON user_role.role_id = role.id " +
            "WHERE users.tenant_id = ?1 AND role.id IN (3,4) AND deleted=false " +
            "ORDER BY RANDOM() LIMIT ?2", nativeQuery = true)
    List<User> findRandomUsers(UUID tenantId, int limit);

    @Query(value = "SELECT users.* FROM users " +
            "LEFT JOIN user_role ON users.id = user_role.user_id " +
            "LEFT JOIN role ON user_role.role_id = role.id " +
            "LEFT JOIN user_tenant_location ON user_tenant_location.user_id = users.id " +
            "WHERE users.tenant_id = ?1 AND role.id IN (3,4) AND deleted=false AND user_tenant_location.tenant_location_id = ?2 AND user_tenant_location.tenant_category_id = ?3 " +
            "ORDER BY RANDOM() LIMIT ?4", nativeQuery = true)
    List<User> findRandomUsersInLocation(UUID tenantId, UUID locationId, Integer categoryId, int limit);

    @Query(value = "SELECT users.* FROM users " +
            "LEFT JOIN user_role ON users.id = user_role.user_id " +
            "LEFT JOIN role ON user_role.role_id = role.id " +
            "WHERE users.tenant_id = ?1 AND role.id IN (3,4) AND deleted=false", nativeQuery = true)
    List<User> findAllByTenantIdAndRoles(UUID tenantId);

    @Query(value = "SELECT users.* FROM users " +
            "LEFT JOIN user_role ON users.id = user_role.user_id " +
            "LEFT JOIN role ON user_role.role_id = role.id " +
            "WHERE users.tenant_id = ?1 AND deleted=false", nativeQuery = true)
    List<User> findAllByTenantId(UUID tenantId);

    @Query(value = "SELECT users.* FROM users " +
            "LEFT JOIN user_tenant_location ON users.id = user_tenant_location.user_id " +
            "WHERE user_tenant_location.tenant_location_id = ?1 AND user_tenant_location.tenant_category_id = ?2 AND deleted=false", nativeQuery = true)
    List<User> findAllByLocationCategory(UUID location, Integer categoryId);
}
