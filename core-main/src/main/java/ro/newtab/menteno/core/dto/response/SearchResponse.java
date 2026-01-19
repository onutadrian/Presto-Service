package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import ro.newtab.menteno.core.db.enumeration.SearchResponseType;

@Data
public class SearchResponse {
    private String title;
    private SearchResponseType type;
    private String description;
}
