package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class SaveTenantRequest {
    @NotEmpty
    private String name;
    private short allowedLocations;
    private int allowedRooms;
    @NotEmpty
    private String accountFirstName;
    @NotEmpty
    private String accountLastName;
    private String contactPhone;
    private String billingAddress;
    @NotEmpty
    private String accountEmail;
    private String initialPassword;
    @NotEmpty
    private String language;
    private String vatId;
}
