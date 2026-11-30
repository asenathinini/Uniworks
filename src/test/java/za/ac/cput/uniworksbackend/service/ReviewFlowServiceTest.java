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
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.dto.Dtos.ReviewRequest;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.repository.ReviewRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static za.ac.cput.uniworksbackend.TestData.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReviewFlowServiceTest {

    @Mock private ReviewRepository reviews;
    @Mock private JobAssignmentRepository assignments;
    @Mock private UserRepository users;
    @Mock private DtoMapper mapper;

    private ReviewFlowService service;
    private final AuthUser studentAuth = new AuthUser(1L, User.UserRole.STUDENT);
    private final AuthUser clientAuth = new AuthUser(2L, User.UserRole.CLIENT);

    @BeforeEach
    void setUp() {
        service = new ReviewFlowService(reviews, assignments, users, mapper);
        when(reviews.save(any(Review.class))).thenAnswer(inv -> inv.getArgument(0));
        when(users.findById(1L)).thenReturn(Optional.of(user(1L, User.UserRole.STUDENT)));
        when(users.findById(2L)).thenReturn(Optional.of(user(2L, User.UserRole.CLIENT)));
    }

    private JobAssignment assignment(JobAssignment.AssignmentStatus status) {
        Job job = job(10L, client(2L), Job.JobStatus.COMPLETED);
        Application app = application(100L, job, student(1L), Application.ApplicationStatus.ACCEPTED);
        JobAssignment a = za.ac.cput.uniworksbackend.TestData.assignment(50L, app, status);
        when(assignments.findById(50L)).thenReturn(Optional.of(a));
        return a;
    }

    private static ApiException thrown(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ApiException.class, e);
    }

    @Test
    void bothPartiesCanReviewCompletedAssignment() {
        assignment(JobAssignment.AssignmentStatus.COMPLETED);

        service.create(new ReviewRequest(50L, 5, "Great"), studentAuth);
        service.create(new ReviewRequest(50L, 4, "Paid on time"), clientAuth);

        ArgumentCaptor<Review> saved = ArgumentCaptor.forClass(Review.class);
        verify(reviews, times(2)).save(saved.capture());
        assertEquals(1L, saved.getAllValues().get(0).getReviewer().getId());
        assertEquals(2L, saved.getAllValues().get(1).getReviewer().getId());
    }

    @Test
    void cannotReviewBeforeCompletion() {
        assignment(JobAssignment.AssignmentStatus.IN_PROGRESS);
        assertEquals(HttpStatus.CONFLICT,
                thrown(() -> service.create(new ReviewRequest(50L, 5, "x"), studentAuth)).getStatus());
    }

    @Test
    void cannotReviewTwice() {
        assignment(JobAssignment.AssignmentStatus.COMPLETED);
        when(reviews.existsByAssignment_AssignmentIdAndReviewer_Id(50L, 1L)).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT,
                thrown(() -> service.create(new ReviewRequest(50L, 5, "x"), studentAuth)).getStatus());
        verify(reviews, never()).save(any(Review.class));
    }

    @Test
    void outsidersCannotReview() {
        assignment(JobAssignment.AssignmentStatus.COMPLETED);
        assertEquals(HttpStatus.FORBIDDEN, thrown(() ->
                service.create(new ReviewRequest(50L, 5, "x"), new AuthUser(99L, User.UserRole.STUDENT))).getStatus());
        assertEquals(HttpStatus.FORBIDDEN, thrown(() ->
                service.create(new ReviewRequest(50L, 5, "x"), new AuthUser(2L, User.UserRole.STUDENT))).getStatus());
    }

    @Test
    void unknownAssignmentIsNotFound() {
        when(assignments.findById(404L)).thenReturn(Optional.empty());
        assertEquals(HttpStatus.NOT_FOUND,
                thrown(() -> service.create(new ReviewRequest(404L, 5, "x"), studentAuth)).getStatus());
    }
}
