package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.JobSkill;
import za.ac.cput.uniworksbackend.repository.JobSkillRepository;

import java.util.List;

@Service
public class JobSkillService implements IJobSkillService {

    private final JobSkillRepository repository;

    @Autowired
    public JobSkillService(JobSkillRepository repository) {
        this.repository = repository;
    }

    @Override
    public JobSkill create(JobSkill jobSkill) {
        return this.repository.save(jobSkill);
    }

    @Override
    public JobSkill read(JobSkill.JobSkillId id) {
        return this.repository.findById(id).orElse(null);
    }

    @Override
    public JobSkill update(JobSkill jobSkill) {
        if (this.repository.existsById(jobSkill.getId())) {
            return this.repository.save(jobSkill);
        }
        return null;
    }

    @Override
    public boolean delete(JobSkill.JobSkillId id) {
        if (this.repository.existsById(id)) {
            this.repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<JobSkill> getAll() {
        return this.repository.findAll();
    }
}