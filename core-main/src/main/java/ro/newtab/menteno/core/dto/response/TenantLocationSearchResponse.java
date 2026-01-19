package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.UUID;

@Data
public class TenantLocationSearchResponse {
    private UUID id;
    private String name;
}
