package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.repository.StudentRepository;

import java.util.List;

@Service
public class StudentService implements IStudentService {

    private final StudentRepository repository;

    @Autowired
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Student create(Student student) {
        return this.repository.save(student);
    }

    @Override
    public Student read(Long studentId) {
        return this.repository.findById(studentId).orElse(null);
    }

    @Override
    public Student update(Student student) {
        if (this.repository.existsById(student.getStudentId())) {
            return this.repository.save(student);
        }
        return null;
    }

    @Override
    public boolean delete(Long studentId) {
        if (this.repository.existsById(studentId)) {
            this.repository.deleteById(studentId);
            return true;
        }
        return false;
    }

    @Override
    public List<Student> getAll() {
        return this.repository.findAll();
    }
}