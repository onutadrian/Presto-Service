package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ro.newtab.menteno.core.dto.WorkOrderPhotoDTO;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "work_order_photo")
public class WorkOrderPhoto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private LocalDateTime uploadDate;
    @Column
    private String fileName;
    @Column
    private String contentType;
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "work_order_id")
    @Fetch(value = FetchMode.JOIN)
    private WorkOrder workOrder;

    public WorkOrderPhotoDTO toDTO() {
        WorkOrderPhotoDTO workOrderPhotoDTO = new WorkOrderPhotoDTO();
        workOrderPhotoDTO.setId(id);
        workOrderPhotoDTO.setUploadDate(uploadDate);
        workOrderPhotoDTO.setFileName(fileName);
        workOrderPhotoDTO.setContentType(contentType);

        return workOrderPhotoDTO;
    }
}
