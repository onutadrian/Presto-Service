package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class UserDetailedSearchResponse {
    private Long id;
    private String name;
    private String profileImageType;
    private byte[] profileImageContent;
}
