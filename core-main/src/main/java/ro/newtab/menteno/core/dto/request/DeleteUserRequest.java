package ro.newtab.menteno.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class DeleteUserRequest {
    @NotEmpty
    private List<Long> users;
}
