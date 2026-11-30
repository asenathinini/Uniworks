package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.Course;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByStudyField_StudyFieldIdAndActiveTrueOrderByCourseNameAsc(Long studyFieldId);
    Optional<Course> findByCourseIdAndStudyField_StudyFieldIdAndActiveTrue(Long courseId, Long studyFieldId);
    Optional<Course> findByStudyField_StudyFieldIdAndCourseNameIgnoreCase(Long studyFieldId, String courseName);
}
