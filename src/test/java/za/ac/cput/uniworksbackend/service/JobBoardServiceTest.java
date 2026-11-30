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
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.JobRequest;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static za.ac.cput.uniworksbackend.TestData.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JobBoardServiceTest {

    @Mock private JobRepository jobs;
    @Mock private ClientRepository clients;
    @Mock private CategoryRepository categories;
    @Mock private SkillRepository skills;
    @Mock private JobSkillRepository jobSkills;
    @Mock private ApplicationRepository applications;
    @Mock private DtoMapper mapper;

    private JobBoardService service;
    private final AuthUser clientAuth = new AuthUser(2L, User.UserRole.CLIENT);
    private final AuthUser studentAuth = new AuthUser(1L, User.UserRole.STUDENT);

    @BeforeEach
    void setUp() {
        service = new JobBoardService(jobs, clients, categories, skills, jobSkills, applications, mapper);
        when(jobs.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private JobRequest request() {
        return new JobRequest(1L, "Logo", "Short", "Design a logo", null, new BigDecimal("500"),
                null, null, null, null, null, LocalDate.now().plusDays(5), null);
    }

    private static ApiException thrown(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ApiException.class, e);
    }

    @Test
    void clientCreatesOpenJobWithReferenceAndDefaults() {
        when(clients.findById(2L)).thenReturn(Optional.of(client(2L)));
        when(categories.findById(1L)).thenReturn(Optional.of(category()));

        service.create(request(), clientAuth);

        ArgumentCaptor<Job> saved = ArgumentCaptor.forClass(Job.class);
        verify(jobs).save(saved.capture());
        Job job = saved.getValue();
        assertEquals(Job.JobStatus.OPEN, job.getStatus());
        assertEquals(Job.PaymentType.FIXED, job.getPaymentType());
        assertEquals(Job.WorkMode.REMOTE, job.getWorkMode());
        assertTrue(job.getJobReference().startsWith("JOB-"));
        assertNotNull(job.getCreatedAt());
        assertNotNull(job.getUpdatedAt());
    }

    @Test
    void studentCannotCreateJob() {
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.create(request(), studentAuth)).getStatus());
        verify(jobs, never()).save(any(Job.class));
    }

    @Test
    void unknownCategoryIsBadRequest() {
        when(clients.findById(2L)).thenReturn(Optional.of(client(2L)));
        when(categories.findById(1L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.BAD_REQUEST, thrown(() -> service.create(request(), clientAuth)).getStatus());
    }

    @Test
    void ownerCanCloseAndReopen() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client(2L), Job.JobStatus.OPEN)));
        service.changeStatus(10L, Job.JobStatus.CLOSED, clientAuth);

        ArgumentCaptor<Job> saved = ArgumentCaptor.forClass(Job.class);
        verify(jobs).save(saved.capture());
        assertEquals(Job.JobStatus.CLOSED, saved.getValue().getStatus());
        assertNotNull(saved.getValue().getUpdatedAt());
    }

    @Test
    void invalidStatusTransitionsAreRejected() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client(2L), Job.JobStatus.CLOSED)));
        assertEquals(HttpStatus.CONFLICT,
                thrown(() -> service.changeStatus(10L, Job.JobStatus.IN_PROGRESS, clientAuth)).getStatus());

        when(jobs.findById(11L)).thenReturn(Optional.of(job(11L, client(2L), Job.JobStatus.COMPLETED)));
        assertEquals(HttpStatus.CONFLICT,
                thrown(() -> service.changeStatus(11L, Job.JobStatus.OPEN, clientAuth)).getStatus());
    }

    @Test
    void otherClientCannotModifyJob() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client(2L), Job.JobStatus.OPEN)));
        AuthUser other = new AuthUser(3L, User.UserRole.CLIENT);
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.update(10L, request(), other)).getStatus());
        assertEquals(HttpStatus.FORBIDDEN, thrown(() -> service.delete(10L, other)).getStatus());
        assertEquals(HttpStatus.FORBIDDEN,
                thrown(() -> service.changeStatus(10L, Job.JobStatus.CLOSED, other)).getStatus());
    }

    @Test
    void jobWithApplicationsCannotBeDeleted() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client(2L), Job.JobStatus.OPEN)));
        when(applications.countByJob_JobId(10L)).thenReturn(3L);
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.delete(10L, clientAuth)).getStatus());
        verify(jobs, never()).delete(any(Job.class));
    }

    @Test
    void nonOpenJobCannotBeEdited() {
        when(jobs.findById(10L)).thenReturn(Optional.of(job(10L, client(2L), Job.JobStatus.IN_PROGRESS)));
        assertEquals(HttpStatus.CONFLICT, thrown(() -> service.update(10L, request(), clientAuth)).getStatus());
    }
}
