package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UpdateLocationNameRequest {
    @NotEmpty
    private String name;
}
