package ro.newtab.menteno.core.db.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.dto.UserUnavailabilityDTO;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "user_unavailability")
public class UserUnavailability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "user_id")
    @Fetch(value = FetchMode.JOIN)
    @JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
    private User user;

    @Column
    private LocalDate startDate;
    @Column
    private LocalDate endDate;

    public UserUnavailabilityDTO toDTO() {
        UserUnavailabilityDTO userUnavailabilityDTO = new UserUnavailabilityDTO();
        userUnavailabilityDTO.setId(id);
        userUnavailabilityDTO.setStartDate(startDate);
        userUnavailabilityDTO.setEndDate(endDate);

        return userUnavailabilityDTO;
    }
}
