package za.ac.cput.uniworksbackend.config;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminSeederTest {

    private final UserRepository users = mock(UserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private AdminSeeder seeder(String email, String password) {
        return new AdminSeeder(users, encoder, email, password, "Uniworks Admin");
    }

    @Test
    void createsAdminWithHashedPasswordAndLowercaseEmail() {
        when(users.findByEmail("boss@uniworks.co.za")).thenReturn(Optional.empty());

        seeder("  Boss@Uniworks.co.za ", "s3cret-pass").seed();

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals(User.UserRole.ADMIN, saved.getValue().getRole());
        assertEquals("boss@uniworks.co.za", saved.getValue().getEmail());
        assertNotEquals("s3cret-pass", saved.getValue().getPasswordHash());
        assertTrue(encoder.matches("s3cret-pass", saved.getValue().getPasswordHash()));
    }

    @Test
    void doesNothingWhenNotConfigured() {
        seeder("", "").seed();
        seeder(null, null).seed();
        seeder("boss@uniworks.co.za", "").seed();
        verifyNoInteractions(users);
    }

    @Test
    void rejectsShortPassword() {
        seeder("boss@uniworks.co.za", "short").seed();
        verify(users, never()).save(any(User.class));
    }

    @Test
    void neverTouchesAnExistingAccount() {
        User existingClient = new User.Builder().setId(3L).setFullName("Acme")
                .setEmail("boss@uniworks.co.za").setPasswordHash("x").setRole(User.UserRole.CLIENT).build();
        when(users.findByEmail("boss@uniworks.co.za")).thenReturn(Optional.of(existingClient));

        seeder("boss@uniworks.co.za", "s3cret-pass").seed();

        verify(users, never()).save(any(User.class));
    }
}
