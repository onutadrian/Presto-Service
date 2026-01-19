package ro.newtab.menteno.core.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class GuestLocationData {
    private LocationImageResponse logo;
    private List<TenantCategorySearchResponse> categories;
}
