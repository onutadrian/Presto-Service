package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.dto.WorkOrderHistoryDTO;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "work_order_history")
public class WorkOrderHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "text")
    private String comment;
    @Column(name = "status", columnDefinition = "int2")
    private WorkOrderStatus status;
    @ManyToOne
    @JoinColumn(name = "modified_by")
    private User modifiedBy;
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "work_order_id")
    @Fetch(value = FetchMode.JOIN)
    private WorkOrder workOrder;
    @Column
    private LocalDateTime creationDate;

    public WorkOrderHistoryDTO toDTO() {
        WorkOrderHistoryDTO workOrderHistoryDTO = new WorkOrderHistoryDTO();
        workOrderHistoryDTO.setId(id);
        workOrderHistoryDTO.setComment(comment);
        workOrderHistoryDTO.setStatus(status);
        if (modifiedBy != null) {
            workOrderHistoryDTO.setModifiedBy(modifiedBy.toDTO());
        }
        workOrderHistoryDTO.setCreationDate(creationDate);

        return workOrderHistoryDTO;
    }
}
