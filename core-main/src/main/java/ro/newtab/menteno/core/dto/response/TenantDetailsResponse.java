package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class TenantDetailsResponse {
    private String name;
    private short allowedLocations;
    private int allowedRooms;
    private String accountFirstName;
    private String accountLastName;
    private String contactPhone;
    private String billingAddress;
    private String accountEmail;
    private String initialPassword;
    private String language;
    private String vatId;
    private boolean enabled;
}
