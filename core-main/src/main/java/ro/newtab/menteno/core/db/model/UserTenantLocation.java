package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.dto.UserTenantLocationDTO;
import ro.newtab.menteno.core.dto.response.UserTenantLocationProfileResponse;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "user_tenant_location")
public class UserTenantLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "tenant_location_id")
    private TenantLocation location;

    @OneToOne
    @JoinColumn(name = "tenant_category_id")
    private TenantCategory category;

    public UserTenantLocationDTO toDTO(String language) {
        UserTenantLocationDTO userTenantLocationDTO = new UserTenantLocationDTO();
        userTenantLocationDTO.setId(id);
        userTenantLocationDTO.setLocation(location.toDTO(language, false, false, false, false));
        if (category != null) {
            userTenantLocationDTO.setCategory(category.toDTO(language));
        }

        return userTenantLocationDTO;
    }

    public UserTenantLocationProfileResponse toProfileResponse() {
        UserTenantLocationProfileResponse response = new UserTenantLocationProfileResponse();
        if (location != null) {
            response.setName(location.getName());
            response.setId(location.getId());
        }
        return response;
    }
}
