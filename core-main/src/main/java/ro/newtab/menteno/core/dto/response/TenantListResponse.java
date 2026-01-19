package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.UUID;

@Data
public class TenantListResponse {
    private UUID id;
    private String name;
    private int locationCount;
    private int roomCount;
    private String contactPersonFirstName;
    private String contactPersonLastName;
    private String contactEmail;
    private boolean demoAccount;
    private String language;
    private boolean enabled;
}
