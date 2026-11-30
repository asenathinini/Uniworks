package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Skill;
import za.ac.cput.uniworksbackend.repository.SkillRepository;

import java.util.List;

@Service
public class SkillService implements ISkillService {

    private final SkillRepository repository;

    @Autowired
    public SkillService(SkillRepository repository) {
        this.repository = repository;
    }

    @Override
    public Skill create(Skill skill) {
        return this.repository.save(skill);
    }

    @Override
    public Skill read(Long skillId) {
        return this.repository.findById(skillId).orElse(null);
    }

    @Override
    public Skill update(Skill skill) {
        if (this.repository.existsById(skill.getSkillId())) {
            return this.repository.save(skill);
        }
        return null;
    }

    @Override
    public boolean delete(Long skillId) {
        if (this.repository.existsById(skillId)) {
            this.repository.deleteById(skillId);
            return true;
        }
        return false;
    }

    @Override
    public List<Skill> getAll() {
        return this.repository.findAll();
    }
}