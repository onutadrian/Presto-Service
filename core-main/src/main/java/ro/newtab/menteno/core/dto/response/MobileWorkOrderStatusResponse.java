package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class MobileWorkOrderStatusResponse {
    private int assigned;
    private int resolved;
    private int urgent;
    private int normal;
}
