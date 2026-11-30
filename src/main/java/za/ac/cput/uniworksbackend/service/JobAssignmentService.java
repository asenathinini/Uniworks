package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.JobAssignment;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;

import java.util.List;

@Service
public class JobAssignmentService implements IJobAssignmentService {

    private final JobAssignmentRepository repository;

    @Autowired
    public JobAssignmentService(JobAssignmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public JobAssignment create(JobAssignment jobAssignment) {
        return this.repository.save(jobAssignment);
    }

    @Override
    public JobAssignment read(Long assignmentId) {
        return this.repository.findById(assignmentId).orElse(null);
    }

    @Override
    public JobAssignment update(JobAssignment jobAssignment) {
        if (this.repository.existsById(jobAssignment.getAssignmentId())) {
            return this.repository.save(jobAssignment);
        }
        return null;
    }

    @Override
    public boolean delete(Long assignmentId) {
        if (this.repository.existsById(assignmentId)) {
            this.repository.deleteById(assignmentId);
            return true;
        }
        return false;
    }

    @Override
    public List<JobAssignment> getAll() {
        return this.repository.findAll();
    }
}