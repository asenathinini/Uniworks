package za.ac.cput.uniworksbackend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.JobAssignment;
import za.ac.cput.uniworksbackend.domain.Review;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.ReviewDto;
import za.ac.cput.uniworksbackend.dto.Dtos.ReviewRequest;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.repository.ReviewRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.util.List;

@Service
public class ReviewFlowService {

    private final ReviewRepository reviews;
    private final JobAssignmentRepository assignments;
    private final UserRepository users;
    private final DtoMapper mapper;

    public ReviewFlowService(ReviewRepository reviews, JobAssignmentRepository assignments,
                             UserRepository users, DtoMapper mapper) {
        this.reviews = reviews;
        this.assignments = assignments;
        this.users = users;
        this.mapper = mapper;
    }


    @Transactional
    public ReviewDto create(ReviewRequest r, AuthUser auth) {
        JobAssignment assignment = assignments.findById(r.assignmentId())
                .orElseThrow(() -> ApiException.notFound("Assignment not found"));
        requireParty(assignment, auth);
        if (assignment.getStatus() != JobAssignment.AssignmentStatus.COMPLETED) {
            throw ApiException.conflict("Reviews can only be left once the assignment is COMPLETED");
        }
        if (reviews.existsByAssignment_AssignmentIdAndReviewer_Id(assignment.getAssignmentId(), auth.id())) {
            throw ApiException.conflict("You have already reviewed this assignment");
        }
        User reviewer = users.findById(auth.id())
                .orElseThrow(() -> ApiException.unauthorized("Account no longer exists"));
        Review saved = reviews.save(new Review.Builder()
                .setAssignment(assignment)
                .setReviewer(reviewer)
                .setRating(r.rating())
                .setComment(r.comment().trim())
                .build());
        return mapper.review(saved);
    }


    @Transactional(readOnly = true)
    public List<ReviewDto> receivedBy(Long userId) {
        return reviews.findReceivedBy(userId).stream().map(mapper::review).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> forAssignment(Long assignmentId, AuthUser auth) {
        JobAssignment assignment = assignments.findById(assignmentId)
                .orElseThrow(() -> ApiException.notFound("Assignment not found"));
        requireParty(assignment, auth);
        return reviews.findByAssignment_AssignmentId(assignmentId).stream().map(mapper::review).toList();
    }

    private void requireParty(JobAssignment a, AuthUser auth) {
        Application app = a.getApplication();
        boolean student = auth.isStudent() && app.getStudent().getStudentId().equals(auth.id());
        boolean client = auth.isClient() && app.getJob().getClient().getClientId().equals(auth.id());
        if (!student && !client) {
            throw ApiException.forbidden("You are not part of this assignment");
        }
    }
}