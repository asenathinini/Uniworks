package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.factory.StudentFactory;
import za.ac.cput.uniworksbackend.factory.UserFactory;
import za.ac.cput.uniworksbackend.repository.StudentRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    private User user;
    private Student student;

    @BeforeEach
    void setUp() {
        user = UserFactory.createUser(
                "John Smith",
                "john@student.com",
                "password123",
                "0712345678",
                User.UserRole.STUDENT
        );

        user = new User.Builder()
                .copy(user)
                .setId(1L)
                .build();

        student = StudentFactory.createStudent(
                user,
                "Software development student",
                "ICT Applications Development",
                "CPUT",
                "Cape Town",
                null
        );

        student = new Student.Builder()
                .copy(student)
                .setStudentId(1L)
                .build();
    }

    @Test
    void create() {
        when(repository.save(student)).thenReturn(student);

        Student result = service.create(student);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        assertEquals(user, result.getUser());
        verify(repository).save(student);
    }

    @Test
    void read() {
        when(repository.findById(1L)).thenReturn(Optional.of(student));

        Student result = service.read(1L);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        verify(repository).findById(1L);
    }

    @Test
    void readNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        Student result = service.read(99L);

        assertNull(result);
        verify(repository).findById(99L);
    }

    @Test
    void update() {
        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(student)).thenReturn(student);

        Student result = service.update(student);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        verify(repository).existsById(1L);
        verify(repository).save(student);
    }

    @Test
    void updateNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        Student missingStudent = new Student.Builder()
                .copy(student)
                .setStudentId(99L)
                .build();

        Student result = service.update(missingStudent);

        assertNull(result);
        verify(repository).existsById(99L);
        verify(repository, never()).save(any(Student.class));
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
        Student secondStudent = new Student.Builder()
                .setStudentId(2L)
                .setUser(user)
                .setBio("Second student")
                .setCourse("Computer Science")
                .setInstitution("CPUT")
                .setLocation("Cape Town")
                .build();

        List<Student> students = Arrays.asList(student, secondStudent);

        when(repository.findAll()).thenReturn(students);

        List<Student> result = service.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getStudentId());
        assertEquals(2L, result.get(1).getStudentId());
        verify(repository).findAll();
    }
}