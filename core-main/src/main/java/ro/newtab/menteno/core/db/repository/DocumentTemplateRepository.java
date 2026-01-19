package ro.newtab.menteno.core.db.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.newtab.menteno.core.db.enumeration.DocumentTypeEnum;
import ro.newtab.menteno.core.db.model.DocumentTemplate;

import java.util.Optional;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, Integer> {
    Optional<DocumentTemplate> findByActiveAndDocumentTypeAndLanguage(boolean active, DocumentTypeEnum documentType, String language);
}
