package ro.newtab.menteno.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ro.newtab.menteno.core.db.model.TenantCategory;

@Data
@AllArgsConstructor
public class CategoryCount {
    private TenantCategory category;
    private long count;
}
