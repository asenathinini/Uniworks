package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.StudyField;
import java.util.List;
import java.util.Optional;

public interface StudyFieldRepository extends JpaRepository<StudyField, Long> {
    List<StudyField> findByActiveTrueOrderByFieldNameAsc();
    Optional<StudyField> findByFieldNameIgnoreCase(String fieldName);
}
