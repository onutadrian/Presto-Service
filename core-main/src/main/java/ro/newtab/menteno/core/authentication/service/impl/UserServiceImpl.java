package ro.newtab.menteno.core.authentication.service.impl;

import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.authentication.dto.UserDTO;
import ro.newtab.menteno.core.authentication.model.ConfirmationToken;
import ro.newtab.menteno.core.authentication.model.QUser;
import ro.newtab.menteno.core.authentication.model.Role;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.authentication.repository.ConfirmationTokenRepository;
import ro.newtab.menteno.core.authentication.repository.RoleRepository;
import ro.newtab.menteno.core.authentication.repository.UserRepository;
import ro.newtab.menteno.core.authentication.service.MFATokenService;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.utilities.PasswordGenerator;
import ro.newtab.menteno.core.db.enumeration.TeamMemberStatus;
import ro.newtab.menteno.core.db.model.UserTenantLocation;
import ro.newtab.menteno.core.db.model.UserUnavailability;
import ro.newtab.menteno.core.db.repository.WorkOrderHistoryRepository;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ConfirmationTokenRepository confirmationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MFATokenService mfaTokenService;
    private final WorkOrderHistoryRepository workOrderHistoryRepository;

    @Override
    public User find(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public Optional<User> findByIdAndTenant(Long id, UUID tenantId) {
        return userRepository.findByIdAndTenantIdAndDeleted(id, tenantId, false);
    }

    @Override
    public void update(User user) {
        userRepository.save(user);
    }

    @Override
    public void updateAll(List<User> users) {
        userRepository.saveAll(users);
    }

    @Override
    public void delete(User user) {
        userRepository.delete(user);
    }

    @Override
    public void softDelete(User user) {
        user.setDeleted(true);
        user.setEnabled(false);
        user.setAccountNonLocked(false);
        userRepository.save(user);
    }

    @Override
    public User registerNewAccount(UserDTO accountDto) throws BadRequestException {
        if (emailExists(accountDto.getEmail())) {
            throw new BadRequestException("An account with this email address is already registered", ErrorCodeEnum.USER_ALREADY_EXISTS.getValue());
        }

        User newUser = new User();
        newUser.setEmail(accountDto.getEmail());
        newUser.setFirstName(accountDto.getFirstName());
        newUser.setLastName(accountDto.getLastName());
        String password = PasswordGenerator.generatePassword();
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setAccountNonExpired(true);
        newUser.setAccountNonLocked(true);
        newUser.setEnabled(false);
        newUser.setCredentialsNonExpired(true);
        newUser.setTenantId(accountDto.getTenantId());
        newUser.setSecret(mfaTokenService.generateSecretKey());

        Set<Role> roleSet = new HashSet<>();
        for (ERole e : accountDto.getRoles()) {
            Optional<Role> role = roleRepository.findByName(e);
            role.ifPresent(roleSet::add);
        }
        newUser.setRoles(roleSet);

        return userRepository.save(newUser);
    }

    @Override
    public Page<User> getAll(UUID tenantId, String name, Pageable pageable) {
        QUser qUser = QUser.user;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qUser.tenantId.eq(tenantId));
        query.and(qUser.deleted.eq(false));

        if (name != null) {
            query.and(qUser.email.containsIgnoreCase(name).or(qUser.firstName.containsIgnoreCase(name).or(qUser.lastName.containsIgnoreCase(name))));
        }

        return userRepository.findAll(query, pageable);
    }

    @Override
    public Page<User> getAllInLocation(UUID tenantId, UUID selectedLocation, String name, Pageable pageable) {
        QUser qUser = QUser.user;

        BooleanBuilder query = new BooleanBuilder();
        query.and(qUser.tenantId.eq(tenantId));
        query.and(qUser.deleted.eq(false));
        query.and(qUser.locations.any().location.id.eq(selectedLocation)).or(qUser.roles.any().id.eq((short) 2).and(qUser.tenantId.eq(tenantId)));

        if (name != null) {
            query.and(qUser.email.containsIgnoreCase(name).or(qUser.firstName.containsIgnoreCase(name).or(qUser.lastName.containsIgnoreCase(name))));
        }

        return userRepository.findAll(query, pageable);
    }

    @Override
    public Iterable<User> getAll(UUID tenantId) {
        return userRepository.findAll();
    }

    @Override
    public List<User> getRandomUsers(UUID tenantId, int limit) {
        return userRepository.findRandomUsers(tenantId, limit);
    }

    @Override
    public List<User> getRandomUsersInLocation(UUID tenantId, int limit, UUID locationId, Integer categoryId) {
        return userRepository.findRandomUsersInLocation(tenantId, locationId, categoryId, limit);
    }

    @Override
    public List<User> getAllByTenantAndRole(UUID tenantId) {
        return userRepository.findAllByTenantIdAndRoles(tenantId);
    }

    @Override
    public List<User> getAllByTenant(UUID tenantId) {
        return userRepository.findAllByTenantId(tenantId);
    }

    @Override
    public void createVerificationTokenFor(User user, String token) {
        final ConfirmationToken myToken = new ConfirmationToken(user, token);
        confirmationTokenRepository.save(myToken);
    }

    @Override
    public boolean emailExists(final String email) {
        return userRepository.findByEmailIgnoreCase(email) != null;
    }

    @Override
    public TeamMemberStatus getStatus(User user) {
        LocalDate currentDate = LocalDate.now();
        if (user.getUnavailabilities() != null) {
            for (UserUnavailability unavailability : user.getUnavailabilities()) {
                LocalDate startDate = unavailability.getStartDate();
                LocalDate endDate = unavailability.getEndDate();

                if ((currentDate.isEqual(startDate) || currentDate.isAfter(startDate)) && currentDate.isBefore(endDate)) {
                    return TeamMemberStatus.INACTIVE;
                }

            }
        }

        int workOrdersInProgress = workOrderHistoryRepository.checkIfUserIsBusy(user.getId());
        if (workOrdersInProgress > 0) return TeamMemberStatus.BUSY;

        return TeamMemberStatus.AVAILABLE;
    }

    @Override
    public UserTenantLocation getUserTenantLocation(UUID location) {
        return null;
    }

    @Override
    public Iterable<User> search(Integer categoryId, String name, UUID tenantId) {
        QUser qUser = QUser.user;
        BooleanBuilder query = new BooleanBuilder();
        query.and(qUser.deleted.isFalse());
        query.and(qUser.enabled.isTrue());
        query.and(qUser.tenantId.eq(tenantId));

        if (name != null) {
            query.and(qUser.firstName.containsIgnoreCase(name).or(qUser.lastName.containsIgnoreCase(name)));
        }

        if (categoryId != null) {
            query.and(qUser.locations.any().category.id.eq(categoryId));
        }

        return userRepository.findAll(query);
    }

    @Override
    public Iterable<User> filter(List<Integer> categories, String name, UUID tenantId) {
        QUser qUser = QUser.user;
        BooleanBuilder query = new BooleanBuilder();
        query.and(qUser.deleted.isFalse());
        query.and(qUser.enabled.isTrue());
        query.and(qUser.tenantId.eq(tenantId));

        if (name != null) {
            query.and(qUser.firstName.containsIgnoreCase(name).or(qUser.lastName.containsIgnoreCase(name)));
        }

        if (categories != null && !categories.isEmpty()) {
            query.and(qUser.locations.any().category.id.in(categories));
        }

        return userRepository.findAll(query);
    }

    @Override
    public Iterable<User> getUsersByIds(List<Long> userIds) {
        return userRepository.findAllById(userIds);
    }
}
