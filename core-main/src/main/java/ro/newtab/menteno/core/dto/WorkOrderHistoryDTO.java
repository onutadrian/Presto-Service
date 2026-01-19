package ro.newtab.menteno.core.dto;

import lombok.Data;
import ro.newtab.menteno.core.authentication.dto.UserDTO;
import ro.newtab.menteno.core.db.model.WorkOrderStatus;

import java.time.LocalDateTime;

@Data
public class WorkOrderHistoryDTO {
    private Long id;
    private String comment;
    private WorkOrderStatus status;
    private UserDTO modifiedBy;
    private LocalDateTime creationDate;
}
