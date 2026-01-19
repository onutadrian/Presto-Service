package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class TenantProfileResponse {
    private String name;
    private String contactFirstName;
    private String contactLastName;
    private String contactEmail;
    private String contactPhone;
    private String vatId;
    private String billingAddress;
}
