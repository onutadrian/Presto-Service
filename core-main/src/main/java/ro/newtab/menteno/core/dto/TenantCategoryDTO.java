package ro.newtab.menteno.core.dto;

import lombok.Data;

@Data
public class TenantCategoryDTO {
    private Integer id;
    private String name;
    private boolean removable;

//    public TenantCategory toEntity(String language) {
//        TenantCategory tenantCategory = new TenantCategory();
//        tenantCategory.setId(id);
//        tenantCategory.setName(name);
//        tenantCategory.setRemovable(removable);
//
//        return tenantCategory;
//    }

}
