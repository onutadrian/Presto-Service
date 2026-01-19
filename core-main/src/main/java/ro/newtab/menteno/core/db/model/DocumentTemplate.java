package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.db.enumeration.DocumentTypeEnum;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "document_template")
public class DocumentTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column
    private String name;
    @Column
    private String fileName;
    @Column
    private String contentType;
    @Column
    private String fileType;
    @Column(name = "document_type", columnDefinition = "int2")
    private DocumentTypeEnum documentType;
    @Column
    private String bucket;
    @Column
    private boolean active;
    @Column
    private String language;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentTemplate)) return false;
        return id != null && id.equals(((DocumentTemplate) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
