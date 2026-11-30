package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.StudentCategory;

import java.util.Collection;
import java.util.List;

public interface StudentCategoryRepository extends JpaRepository<StudentCategory, StudentCategory.StudentCategoryId> {
    List<StudentCategory> findByStudent_StudentId(Long studentId);

    /** Categories for many students in ONE query (category loaded too). */
    @Query("select sc from StudentCategory sc join fetch sc.category where sc.id.studentId in :ids")
    List<StudentCategory> findWithCategoryByStudentIds(@Param("ids") Collection<Long> ids);
}
