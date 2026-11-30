package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.StudentSkill;
import za.ac.cput.uniworksbackend.repository.StudentSkillRepository;

import java.util.List;

@Service
public class StudentSkillService implements IStudentSkillService {

    private final StudentSkillRepository repository;

    @Autowired
    public StudentSkillService(StudentSkillRepository repository) {
        this.repository = repository;
    }

    @Override
    public StudentSkill create(StudentSkill studentSkill) {
        return this.repository.save(studentSkill);
    }

    @Override
    public StudentSkill read(StudentSkill.StudentSkillId id) {
        return this.repository.findById(id).orElse(null);
    }

    @Override
    public StudentSkill update(StudentSkill studentSkill) {
        if (this.repository.existsById(studentSkill.getId())) {
            return this.repository.save(studentSkill);
        }
        return null;
    }

    @Override
    public boolean delete(StudentSkill.StudentSkillId id) {
        if (this.repository.existsById(id)) {
            this.repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<StudentSkill> getAll() {
        return this.repository.findAll();
    }
}