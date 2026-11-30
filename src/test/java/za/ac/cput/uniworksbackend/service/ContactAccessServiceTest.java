package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.ClientDto;
import za.ac.cput.uniworksbackend.dto.Dtos.PageResponse;
import za.ac.cput.uniworksbackend.dto.Dtos.StudentDto;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContactAccessServiceTest {

    @Mock
    private JobAssignmentRepository assignments;

    private ContactAccessService service;

    private final AuthUser admin = new AuthUser(1L, User.UserRole.ADMIN);
    private final AuthUser client = new AuthUser(2L, User.UserRole.CLIENT);
    private final AuthUser student = new AuthUser(3L, User.UserRole.STUDENT);
    private final AuthUser otherStudent = new AuthUser(4L, User.UserRole.STUDENT);

    @BeforeEach
    void setUp() {
        service = new ContactAccessService(assignments);
        when(assignments.existsContactAccess(anyLong(), anyLong(), any())).thenReturn(false);
        when(assignments.findContactableStudentIds(anyLong(), any())).thenReturn(List.of());
    }

    private StudentDto studentProfile(long id) {
        return new StudentDto(
                id,
                "Jane",
                "jane@mycput.ac.za",
                "0712345678",
                "bio",
                "BSc IT",
                "CPUT",
                "Cape Town",
                null,
                List.of(),
                List.of(),
                4.5,
                2,
                LocalDateTime.now(),
                null,
                null,
                null,
                null,
                null,
                null,
                true
        );
    }

    private ClientDto clientProfile(long id) {
        return new ClientDto(
                id,
                "Acme",
                "acme@mail.com",
                "0211234567",
                "Acme Ltd",
                "bio",
                "Cape Town",
                null,
                4.0,
                1,
                LocalDateTime.now()
        );
    }

    @Test
    void strangersSeeNoContactDetailsButEverythingElse() {
        StudentDto seen = service.protect(studentProfile(3L), client);

        assertNull(seen.email());
        assertNull(seen.phone());
        assertEquals("Jane", seen.fullName());
        assertEquals("BSc IT", seen.course());
        assertEquals(4.5, seen.averageRating());

        ClientDto clientSeen = service.protect(clientProfile(2L), student);

        assertNull(clientSeen.email());
        assertNull(clientSeen.phone());
        assertEquals("Acme Ltd", clientSeen.companyName());

        assertNull(service.protect(studentProfile(3L), otherStudent).email());
    }

    @Test
    void ownerAndAdminSeeTheirOwnDetails() {
        assertEquals(
                "jane@mycput.ac.za",
                service.protect(studentProfile(3L), student).email()
        );

        assertEquals(
                "acme@mail.com",
                service.protect(clientProfile(2L), client).email()
        );

        assertEquals(
                "jane@mycput.ac.za",
                service.protect(studentProfile(3L), admin).email()
        );

        assertEquals(
                "acme@mail.com",
                service.protect(clientProfile(2L), admin).email()
        );
    }

    @Test
    void bothSidesSeeEachOthersDetailsOnceTheAcceptanceFeeIsPaid() {
        when(assignments.existsContactAccess(
                2L,
                3L,
                ContactAccessService.FEE_PAID
        )).thenReturn(true);

        assertEquals(
                "jane@mycput.ac.za",
                service.protect(studentProfile(3L), client).email()
        );

        assertEquals(
                "0712345678",
                service.protect(studentProfile(3L), client).phone()
        );

        assertEquals(
                "acme@mail.com",
                service.protect(clientProfile(2L), student).email()
        );

        assertNull(service.protect(studentProfile(4L), client).email());
        assertNull(service.protect(clientProfile(2L), otherStudent).email());
    }

    @Test
    void feePaidStatesExcludeUnpaidAndCancelledAssignments() {
        assertEquals(3, ContactAccessService.FEE_PAID.size());

        assertFalse(ContactAccessService.FEE_PAID.contains(
                za.ac.cput.uniworksbackend.domain.JobAssignment.AssignmentStatus.PENDING_PAYMENT
        ));

        assertFalse(ContactAccessService.FEE_PAID.contains(
                za.ac.cput.uniworksbackend.domain.JobAssignment.AssignmentStatus.CANCELLED
        ));
    }

    @Test
    void searchResultsHideEveryoneExceptStudentsTheClientHasPaidFor() {
        when(assignments.findContactableStudentIds(
                2L,
                ContactAccessService.FEE_PAID
        )).thenReturn(List.of(3L));

        PageResponse<StudentDto> page = new PageResponse<>(
                List.of(studentProfile(3L), studentProfile(4L)),
                0,
                12,
                2,
                1
        );

        PageResponse<StudentDto> seen = service.protect(page, client);

        assertEquals("jane@mycput.ac.za", seen.items().get(0).email());
        assertNull(seen.items().get(1).email());
        assertEquals(2, seen.totalItems());
        assertEquals(12, seen.size());
    }

    @Test
    void searchResultsForStudentsOnlyShowTheirOwnDetails() {
        PageResponse<StudentDto> page = new PageResponse<>(
                List.of(studentProfile(3L), studentProfile(4L)),
                0,
                12,
                2,
                1
        );

        PageResponse<StudentDto> seen = service.protect(page, student);

        assertNotNull(seen.items().get(0).email());
        assertNull(seen.items().get(1).email());
    }

    @Test
    void adminSeesEverythingInSearch() {
        PageResponse<StudentDto> page = new PageResponse<>(
                List.of(studentProfile(3L)),
                0,
                12,
                1,
                1
        );

        assertSame(page, service.protect(page, admin));
    }
}