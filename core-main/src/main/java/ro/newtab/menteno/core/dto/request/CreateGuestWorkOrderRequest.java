package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateGuestWorkOrderRequest {
    private String code;
    @NotNull
    private Integer category;
    @NotBlank
    private String description;
    private boolean urgent;
}
