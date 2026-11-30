package za.ac.cput.uniworksbackend.factory;

import za.ac.cput.uniworksbackend.domain.Category;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.StudentCategory;

public class StudentCategoryFactory {

    public static StudentCategory createStudentCategory(
            Student student,
            Category category) {

        if (student == null) {
            return null;
        }

        if (category == null) {
            return null;
        }

        StudentCategory.StudentCategoryId id =
                new StudentCategory.StudentCategoryId(
                        student.getStudentId(),
                        category.getCategoryId()
                );

        return new StudentCategory.Builder()
                .setId(id)
                .setStudent(student)
                .setCategory(category)
                .build();
    }
}
