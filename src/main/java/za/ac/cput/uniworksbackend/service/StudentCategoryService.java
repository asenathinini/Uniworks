package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.StudentCategory;
import za.ac.cput.uniworksbackend.repository.StudentCategoryRepository;

import java.util.List;

@Service
public class StudentCategoryService implements IStudentCategoryService {

    private final StudentCategoryRepository repository;

    @Autowired
    public StudentCategoryService(StudentCategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentCategory create(StudentCategory studentCategory) {
        return this.repository.save(studentCategory);
    }

    @Override
    public StudentCategory read(StudentCategory.StudentCategoryId id) {
        return this.repository.findById(id).orElse(null);
    }

    @Override
    public StudentCategory update(StudentCategory studentCategory) {
        if (this.repository.existsById(studentCategory.getId())) {
            return this.repository.save(studentCategory);
        }
        return null;
    }

    @Override
    public boolean delete(StudentCategory.StudentCategoryId id) {
        if (this.repository.existsById(id)) {
            this.repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<StudentCategory> getAll() {
        return this.repository.findAll();
    }
}