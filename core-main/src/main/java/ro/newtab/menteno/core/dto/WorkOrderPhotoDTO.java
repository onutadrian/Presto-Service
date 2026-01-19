package ro.newtab.menteno.core.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkOrderPhotoDTO {
    private Long id;
    private LocalDateTime uploadDate;
    private String fileName;
    private String contentType;
}
