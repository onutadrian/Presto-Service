package ro.newtab.menteno.core.authentication.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Where;
import ro.newtab.menteno.core.authentication.dto.UserDTO;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.db.model.UserTenantLocation;
import ro.newtab.menteno.core.db.model.UserUnavailability;
import ro.newtab.menteno.core.dto.UserUnavailabilityDTO;
import ro.newtab.menteno.core.dto.response.UserTenantLocationProfileResponse;

import java.sql.Types;
import java.util.*;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String email;
    @Column
    private String firstName;
    @Column
    private String lastName;
    @Column
    @JsonIgnore
    private String password;
    @Column
    private boolean enabled;
    @Column
    private boolean accountNonExpired;
    @Column
    private boolean accountNonLocked;
    @Column
    private boolean credentialsNonExpired;
    @Column
    private boolean deleted;
    @Column
    private String language;
    @Column
    private String phone;
    private UUID tenantId;
    private boolean mfaEnabled;
    private String secret;
    @Column
    private String profileImageType;
    @Column
    private String profileImage;
    @Lob
    @JdbcTypeCode(Types.VARBINARY)
    @Column(name = "profile_image_content")
    private byte[] profileImageContent;
    @Column
    private UUID selectedLocation;
    @Column
    private String pushNotificationToken;

    @ManyToMany(cascade = {
            CascadeType.DETACH
    }, fetch = FetchType.EAGER)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<UserTenantLocation> locations = new HashSet<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    @Where(clause = "end_date >= CURRENT_DATE")
    @JsonBackReference
    private List<UserUnavailability> unavailabilities = new ArrayList<>();

    public UserDTO toDTO() {
        UserDTO userDTO = new UserDTO();
        userDTO.setId(id);
        userDTO.setEmail(email);
        userDTO.setFirstName(firstName);
        userDTO.setLastName(lastName);
        userDTO.setPhone(phone);
        userDTO.setProfileImage(profileImage);

        List<ERole> rolesList = new ArrayList<>();
        for (Role r : roles) {
            rolesList.add(r.getName());
        }
        userDTO.setRoles(rolesList);

        List<UserTenantLocationProfileResponse> locationsList = new ArrayList<>();
        for (UserTenantLocation l : locations) {
            locationsList.add(l.toProfileResponse());
        }
        userDTO.setLocations(locationsList);

        List<UserUnavailabilityDTO> unavailabilityDTOS = new ArrayList<>();
        for (UserUnavailability unavailability : unavailabilities) {
            unavailabilityDTOS.add(unavailability.toDTO());
        }
        userDTO.setUnavailabilities(unavailabilityDTOS);

        userDTO.setEnabled(enabled);
        userDTO.setDeleted(deleted);
        userDTO.setMfaEnabled(mfaEnabled);
        userDTO.setLanguage(language);
        userDTO.setTenantId(tenantId);
        userDTO.setSelectedLocation(selectedLocation);

        return userDTO;
    }

    public void addUserTenantLocation(UserTenantLocation userTenantLocation) {
        locations.add(userTenantLocation);
        userTenantLocation.setUser(this);
    }

    public void removeTenantLocation(UserTenantLocation userTenantLocation) {
        locations.remove(userTenantLocation);
        userTenantLocation.setUser(null);
    }

    public UserTenantLocation findSelectedLocationById() {
        for (UserTenantLocation userTenantLocation : locations) {
            if (userTenantLocation.getLocation().getId().equals(selectedLocation)) {
                return userTenantLocation;
            }
        }
        return null;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final User user = (User) obj;
        return getEmail().equals(user.getEmail());
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = (prime * result) + ((getEmail() == null) ? 0 : getEmail().hashCode());
        return result;
    }
}
