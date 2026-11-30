package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.repository.JobRepository;

import java.util.List;

@Service
public class JobService implements IJobService {

    private final JobRepository repository;

    @Autowired
    public JobService(JobRepository repository) {
        this.repository = repository;
    }

    @Override
    public Job create(Job job) {
        return this.repository.save(job);
    }

    @Override
    public Job read(Long jobId) {
        return this.repository.findById(jobId).orElse(null);
    }

    @Override
    public Job update(Job job) {
        if (this.repository.existsById(job.getJobId())) {
            return this.repository.save(job);
        }
        return null;
    }

    @Override
    public boolean delete(Long jobId) {
        if (this.repository.existsById(jobId)) {
            this.repository.deleteById(jobId);
            return true;
        }
        return false;
    }

    @Override
    public List<Job> getAll() {
        return this.repository.findAll();
    }
}