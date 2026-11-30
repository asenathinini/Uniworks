package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.factory.ClientFactory;
import za.ac.cput.uniworksbackend.factory.UserFactory;
import za.ac.cput.uniworksbackend.repository.ClientRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository repository;

    @InjectMocks
    private ClientService service;

    private User user;
    private Client client;

    @BeforeEach
    void setUp() {
        user = UserFactory.createUser(
                "ABC Company",
                "company@example.com",
                "password123",
                "0712345678",
                User.UserRole.CLIENT
        );

        user = new User.Builder()
                .copy(user)
                .setId(1L)
                .build();

        client = ClientFactory.createClient(
                user,
                "ABC Company",
                "Technology company",
                "Cape Town",
                null
        );

        client = new Client.Builder()
                .copy(client)
                .setClientId(1L)
                .build();
    }

    @Test
    void create() {
        when(repository.save(client)).thenReturn(client);

        Client result = service.create(client);

        assertNotNull(result);
        assertEquals(1L, result.getClientId());
        assertEquals(user, result.getUser());
        verify(repository).save(client);
    }

    @Test
    void read() {
        when(repository.findById(1L)).thenReturn(Optional.of(client));

        Client result = service.read(1L);

        assertNotNull(result);
        assertEquals(1L, result.getClientId());
        verify(repository).findById(1L);
    }

    @Test
    void readNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Client result = service.read(99L);

        assertNull(result);
        verify(repository).findById(99L);
    }

    @Test
    void update() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(client)).thenReturn(client);

        Client result = service.update(client);

        assertNotNull(result);
        assertEquals(1L, result.getClientId());
        verify(repository).existsById(1L);
        verify(repository).save(client);
    }

    @Test
    void updateNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        Client missingClient = new Client.Builder()
                .copy(client)
                .setClientId(99L)
                .build();

        Client result = service.update(missingClient);

        assertNull(result);
        verify(repository).existsById(99L);
        verify(repository, never()).save(any(Client.class));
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
        Client secondClient = new Client.Builder()
                .setClientId(2L)
                .setUser(user)
                .setCompanyName("XYZ Company")
                .setBio("Second company")
                .setLocation("Cape Town")
                .build();

        List<Client> clients = Arrays.asList(client, secondClient);

        when(repository.findAll()).thenReturn(clients);

        List<Client> result = service.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getClientId());
        assertEquals(2L, result.get(1).getClientId());
        verify(repository).findAll();
    }
}