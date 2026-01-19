package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateTenantRequest {
    @NotEmpty
    private String name;
    @NotEmpty
    private String accountFirstName;
    @NotEmpty
    private String accountLastName;
    private String contactPhone;
    private String billingAddress;
    @NotEmpty
    private String accountEmail;
    @NotEmpty
    private String language;
    @NotEmpty
    private String vatId;
    @NotNull
    private short allowedLocations;
    @NotNull
    private short allowedRooms;
}
