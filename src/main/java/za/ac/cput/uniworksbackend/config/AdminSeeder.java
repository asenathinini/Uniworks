package za.ac.cput.uniworksbackend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.util.Helper;

/**
 * Creates the first administrator on startup when ADMIN_EMAIL and ADMIN_PASSWORD are set.
 * Does nothing when they are blank, and never changes an account that already exists.
 */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminSeeder(UserRepository users,
                       PasswordEncoder encoder,
                       @Value("${uniworks.admin.email:}") String email,
                       @Value("${uniworks.admin.password:}") String password,
                       @Value("${uniworks.admin.full-name:Uniworks Admin}") String fullName) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed();
    }

    /** Package-visible so it can be unit tested without starting Spring. */
    void seed() {
        if (Helper.isNullOrEmpty(email) || Helper.isNullOrEmpty(password)) {
            log.info("No admin account seeded (set ADMIN_EMAIL and ADMIN_PASSWORD to create one)");
            return;
        }
        if (password.length() < 8 || password.length() > 72) {
            log.warn("Admin account NOT created: ADMIN_PASSWORD must be 8-72 characters");
            return;
        }
        String normalised = email.trim().toLowerCase();
        users.findByEmail(normalised).ifPresentOrElse(existing -> {
            if (existing.getRole() != User.UserRole.ADMIN) {
                log.warn("Admin account NOT created: {} is already registered as {}", normalised, existing.getRole());
            }
        }, () -> {
            users.save(new User.Builder()
                    .setFullName(fullName.trim())
                    .setEmail(normalised)
                    .setPasswordHash(encoder.encode(password))
                    .setRole(User.UserRole.ADMIN)
                    .build());
            log.info("Admin account created for {}", normalised);
        });
    }
}
