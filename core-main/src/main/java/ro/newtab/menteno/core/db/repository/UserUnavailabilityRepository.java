package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.newtab.menteno.core.db.model.UserUnavailability;

import java.util.Optional;

@Repository
public interface UserUnavailabilityRepository extends JpaRepository<UserUnavailability, Long> {
    Optional<UserUnavailability> findByIdAndUser_Id(Long id, Long user_id);
}
