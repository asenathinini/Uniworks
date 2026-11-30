package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.factory.UserFactory;
import za.ac.cput.uniworksbackend.repository.UserRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private UserService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = UserFactory.createUser(
                "John Smith",
                "john@gmail.com",
                "password123",
                "0712345678",
                User.UserRole.STUDENT
        );

        user = new User.Builder()
                .copy(user)
                .setId(1L)
                .build();
    }

    @Test
    void create() {
        when(repository.save(user)).thenReturn(user);

        User result = service.create(user);

        assertNotNull(result);
        assertEquals(user.getId(), result.getId());
        assertEquals(user.getEmail(), result.getEmail());
        verify(repository).save(user);
    }

    @Test
    void read() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));

        User result = service.read(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("john@gmail.com", result.getEmail());
        verify(repository).findById(1L);
    }

    @Test
    void readNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        User result = service.read(99L);

        assertNull(result);
        verify(repository).findById(99L);
    }

    @Test
    void update() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(user)).thenReturn(user);

        User result = service.update(user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(repository).existsById(1L);
        verify(repository).save(user);
    }

    @Test
    void updateNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        User missingUser = new User.Builder()
                .copy(user)
                .setId(99L)
                .build();

        User result = service.update(missingUser);

        assertNull(result);
        verify(repository).existsById(99L);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void delete() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean result = service.delete(1L);

        assertTrue(result);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        boolean result = service.delete(99L);

        assertFalse(result);
        verify(repository).existsById(99L);
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void getAll() {
        User secondUser = UserFactory.createUser(
                "Jane Doe",
                "jane@gmail.com",
                "password456",
                "0723456789",
                User.UserRole.CLIENT
        );

        secondUser = new User.Builder()
                .copy(secondUser)
                .setId(2L)
                .build();

        List<User> users = Arrays.asList(user, secondUser);

        when(repository.findAll()).thenReturn(users);

        List<User> result = service.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
        verify(repository).findAll();
    }
}