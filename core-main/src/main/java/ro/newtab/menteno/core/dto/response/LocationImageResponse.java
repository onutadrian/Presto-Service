package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class LocationImageResponse {
    private String logoImageName;
    private String logoImageType;
    private byte[] logoImageContent;
}
