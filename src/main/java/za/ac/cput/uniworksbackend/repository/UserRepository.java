package za.ac.cput.uniworksbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.ac.cput.uniworksbackend.domain.User;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email, Pageable pageable);

    long countByRole(User.UserRole role);

    long countBySuspendedTrue();

    long countByDeletedTrue();

    long countByDeletedFalse();
}