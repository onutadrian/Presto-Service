package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateWorkOrderRequest {
    private Long room;
    @NotNull
    private Integer category;
    @NotBlank
    private String description;
    private boolean urgent;
    private UUID location;
    private String team;
}
