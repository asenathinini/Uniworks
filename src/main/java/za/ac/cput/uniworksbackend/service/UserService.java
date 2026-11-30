package za.ac.cput.uniworksbackend.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.repository.UserRepository;

import java.util.List;


@Service
public class UserService implements IUserService {

    private final UserRepository repository;

    @Autowired
    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User create(User user) {
        return this.repository.save(user);
    }

    @Override
    public User read(Long id) {
        return this.repository.findById(id).orElse(null);
    }

    @Override
    public User update(User user) {
        if (this.repository.existsById(user.getId())) {
            return this.repository.save(user);
        }
        return null;
    }

    @Override
    public boolean delete(Long id) {
        if (this.repository.existsById(id)) {
            this.repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<User> getAll() {
        return this.repository.findAll();
    }
}
