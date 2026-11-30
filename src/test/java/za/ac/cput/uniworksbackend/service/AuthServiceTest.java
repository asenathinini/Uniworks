package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.AuthResponse;
import za.ac.cput.uniworksbackend.dto.Dtos.LoginRequest;
import za.ac.cput.uniworksbackend.dto.Dtos.RegisterRequest;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.ClientRepository;
import za.ac.cput.uniworksbackend.repository.StudentRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.security.TokenService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {

    @Mock private UserRepository users;
    @Mock private StudentRepository students;
    @Mock private ClientRepository clients;
    @Mock private DtoMapper mapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final TokenService tokens = new TokenService("0123456789abcdef0123456789abcdef", 24);
    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, students, clients, encoder, tokens, mapper);
        when(users.save(any(User.class))).thenAnswer(inv ->
                new User.Builder().copy(inv.getArgument(0)).setId(5L).build());
    }

    private RegisterRequest studentRequest(String course) {
        return new RegisterRequest("Jane Doe", "220123456@MyCPUT.ac.za", "password123", "0712345678",
                User.UserRole.STUDENT, null, null, null, course, "CPUT", null);
    }

    @Test
    void registerStudentHashesPasswordAndCreatesProfile() {
        AuthResponse response = service.register(studentRequest("BSc IT"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("220123456@mycput.ac.za", saved.getValue().getEmail());
        assertNotEquals("password123", saved.getValue().getPasswordHash());
        assertTrue(encoder.matches("password123", saved.getValue().getPasswordHash()));
        verify(students).save(any(Student.class));
        verify(clients, never()).save(any(Client.class));
        assertNotNull(response.token());
        assertEquals(5L, tokens.verify(response.token()).orElseThrow().id());
    }

    @Test
    void registerClientCreatesClientProfile() {
        service.register(new RegisterRequest("Acme Ltd", "acme@mail.com", "password123", null,
                User.UserRole.CLIENT, null, null, null, null, null, "Acme"));
        verify(clients).save(any(Client.class));
        verify(students, never()).save(any(Student.class));
    }

    @Test
    void registerAsAdminIsForbidden() {
        ApiException e = assertThrows(ApiException.class, () -> service.register(new RegisterRequest(
                "Sneaky", "sneaky@mail.com", "password123", null, User.UserRole.ADMIN,
                null, null, null, null, null, null)));
        assertEquals(HttpStatus.FORBIDDEN, e.getStatus());
        verify(users, never()).save(any(User.class));
        verify(clients, never()).save(any(Client.class));
        verify(students, never()).save(any(Student.class));
    }

    @Test
    void adminLoginReturnsTokenWithAdminRoleAndNoProfile() {
        User admin = new User.Builder().setId(1L).setFullName("Admin").setEmail("admin@mail.com")
                .setPasswordHash(encoder.encode("password123")).setRole(User.UserRole.ADMIN).build();
        when(users.findByEmail("admin@mail.com")).thenReturn(Optional.of(admin));

        AuthResponse response = service.login(new LoginRequest("admin@mail.com", "password123"));

        assertNull(response.student());
        assertNull(response.client());
        assertEquals(User.UserRole.ADMIN, tokens.verify(response.token()).orElseThrow().role());
        verify(students, never()).findById(any());
        verify(clients, never()).findById(any());
    }

    @Test
    void registerDuplicateEmailIsConflict() {
        when(users.existsByEmail("220123456@mycput.ac.za")).thenReturn(true);
        ApiException e = assertThrows(ApiException.class, () -> service.register(studentRequest("BSc IT")));
        assertEquals(HttpStatus.CONFLICT, e.getStatus());
        verify(users, never()).save(any(User.class));
    }

    @Test
    void registerStudentWithNonCputEmailIsBadRequest() {
        for (String email : new String[]{"jane@gmail.com", "22045481@mycput.ac.za", "2204548170@mycput.ac.za",
                "abc454817@mycput.ac.za", "220454817@cput.ac.za", "220454817@mycput.ac.za.evil.com"}) {
            ApiException e = assertThrows(ApiException.class, () -> service.register(new RegisterRequest(
                    "Jane Doe", email, "password123", null, User.UserRole.STUDENT,
                    null, null, null, "BSc IT", "CPUT", null)), email);
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatus(), email);
        }
        verify(users, never()).save(any(User.class));
    }

    @Test
    void registerStudentWithoutCourseIsBadRequest() {
        ApiException e = assertThrows(ApiException.class, () -> service.register(studentRequest(" ")));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        User stored = new User.Builder().setId(9L).setFullName("Jane").setEmail("jane@mail.com")
                .setPasswordHash(encoder.encode("password123")).setRole(User.UserRole.CLIENT).build();
        when(users.findByEmail("jane@mail.com")).thenReturn(Optional.of(stored));

        AuthResponse response = service.login(new LoginRequest(" Jane@mail.com ", "password123"));
        assertEquals(9L, tokens.verify(response.token()).orElseThrow().id());
    }

    @Test
    void loginFailsWithWrongPasswordOrUnknownEmail() {
        User stored = new User.Builder().setId(9L).setFullName("Jane").setEmail("jane@mail.com")
                .setPasswordHash(encoder.encode("password123")).setRole(User.UserRole.CLIENT).build();
        when(users.findByEmail("jane@mail.com")).thenReturn(Optional.of(stored));

        ApiException wrong = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("jane@mail.com", "nope")));
        assertEquals(HttpStatus.UNAUTHORIZED, wrong.getStatus());

        ApiException unknown = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("who@mail.com", "password123")));
        assertEquals(HttpStatus.UNAUTHORIZED, unknown.getStatus());
    }
}
