package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import za.ac.cput.uniworksbackend.domain.StudentSkill;

import java.util.Collection;
import java.util.List;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, StudentSkill.StudentSkillId> {
    List<StudentSkill> findByStudent_StudentId(Long studentId);

    /** Skills for many students in ONE query (skill loaded too). */
    @Query("select ss from StudentSkill ss join fetch ss.skill where ss.id.studentId in :ids")
    List<StudentSkill> findWithSkillByStudentIds(@Param("ids") Collection<Long> ids);
}