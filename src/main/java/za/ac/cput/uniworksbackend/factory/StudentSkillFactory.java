package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Skill;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.StudentSkill;

public class StudentSkillFactory {

    public static StudentSkill createStudentSkill(
            Student student,
            Skill skill) {

        if (student == null) {
            return null;
        }

        if (skill == null) {
            return null;
        }

        StudentSkill.StudentSkillId id =
                new StudentSkill.StudentSkillId(
                        student.getStudentId(),
                        skill.getSkillId()
                );

        return new StudentSkill.Builder()
                .setId(id)
                .setStudent(student)
                .setSkill(skill)
                .build();
    }
}