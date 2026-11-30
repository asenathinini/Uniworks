package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.repository.ApplicationRepository;

import java.util.List;

@Service
public class ApplicationService implements IApplicationService {

    private final ApplicationRepository repository;

    @Autowired
    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Application create(Application application) {
        return this.repository.save(application);
    }

    @Override
    public Application read(Long applicationId) {
        return this.repository.findById(applicationId).orElse(null);
    }

    @Override
    public Application update(Application application) {
        if (this.repository.existsById(application.getApplicationId())) {
            return this.repository.save(application);
        }
        return null;
    }

    @Override
    public boolean delete(Long applicationId) {
        if (this.repository.existsById(applicationId)) {
            this.repository.deleteById(applicationId);
            return true;
        }
        return false;
    }

    @Override
    public List<Application> getAll() {
        return this.repository.findAll();
    }
}