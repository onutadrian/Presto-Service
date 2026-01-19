package ro.newtab.menteno.core.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserUnavailabilityRequest {
    @NotEmpty
    private String startDate;
    @NotEmpty
    private String endDate;
}
