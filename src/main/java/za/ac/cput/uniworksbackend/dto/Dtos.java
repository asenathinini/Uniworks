package za.ac.cput.uniworksbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import za.ac.cput.uniworksbackend.domain.Application;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.domain.JobAssignment;
import za.ac.cput.uniworksbackend.domain.Payment;
import za.ac.cput.uniworksbackend.domain.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


public final class Dtos {

    private Dtos() {
    }

    public record UserDto(Long id, String fullName, String email, String phone,
                          User.UserRole role, LocalDateTime createdAt) {
    }

    public record SkillDto(Long skillId, String skillName, String description) {
    }

    public record CategoryDto(Long categoryId, String categoryName, String description) {
    }

    public record StudyFieldDto(Long studyFieldId, String fieldName) {
    }

    public record CourseDto(Long courseId, Long studyFieldId, String courseName, String qualificationCode) {
    }

    public record ResidentialAreaDto(Long areaId, String areaName, String city) {
    }

    public record StudentDto(Long studentId, String fullName, String email, String phone,
                             String bio, String course, String institution, String location,
                             String profileImage, List<SkillDto> skills, List<CategoryDto> categories,
                             Double averageRating, int reviewCount, LocalDateTime createdAt,
                             Long courseId, Long studyFieldId, String studyField,
                             Long residentialAreaId, String residentialArea, String streetAddress,
                             boolean needsStudyDetails) {
    }

    public record ClientDto(Long clientId, String fullName, String email, String phone,
                            String companyName, String bio, String location, String profileImage,
                            Double averageRating, int reviewCount, LocalDateTime createdAt) {
    }

    public record JobDto(Long jobId, String jobReference,
                         Long clientId, String clientName, String companyName,
                         Long categoryId, String categoryName,
                         String jobTitle, String summary, String description, String responsibilities,
                         BigDecimal budget, Job.PaymentType paymentType,
                         Integer durationValue, Job.DurationUnit durationUnit,
                         Job.WorkMode workMode, String location, LocalDate deadline,
                         Job.JobStatus status, List<SkillDto> skills, long applicationCount,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record ApplicationDto(Long applicationId, Long jobId, String jobTitle,
                                 Long clientId, String clientName,
                                 Long studentId, String studentName,
                                 String coverLetter, BigDecimal proposedRate,
                                 Application.ApplicationStatus status, LocalDateTime appliedAt,
                                 Long assignmentId) {
    }

    public record AssignmentDto(Long assignmentId, Long applicationId, Long jobId, String jobTitle,
                                Long clientId, String clientName, Long studentId, String studentName,
                                BigDecimal agreedRate, JobAssignment.AssignmentStatus status,
                                LocalDateTime assignedAt, LocalDateTime completedAt) {
    }

    public record ReviewDto(Long reviewId, Long assignmentId, Long reviewerId, String reviewerName,
                            Integer rating, String comment, LocalDateTime createdAt) {
    }

    public record UploadResponse(String url) {
    }

    /** token is null on GET /auth/me. Exactly one of student / client is non-null. */
    public record AuthResponse(String token, UserDto user, StudentDto student, ClientDto client) {
    }

    public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
        public static <T> PageResponse<T> from(Page<T> p) {
            return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(),
                    p.getTotalElements(), p.getTotalPages());
        }
    }

    // ------------------------------------------------------------------ requests

    /** Creates the user AND the student/client profile in one call. */
    public record RegisterRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72, message = "must be 8-72 characters") String password,
            @Size(max = 20) String phone,
            @NotNull User.UserRole role,
            @Size(max = 1000) String bio,
            @Size(max = 150) String location,
            @Size(max = 500) String profileImage,
            // student only (required when role = STUDENT)
            @Size(max = 150) String course,
            @Size(max = 150) String institution,
            // client only
            @Size(max = 150) String companyName,
            Long courseId, Long residentialAreaId, @Size(max = 250) String streetAddress) {
        public RegisterRequest(String fullName, String email, String password, String phone,
                               User.UserRole role, String bio, String location, String profileImage,
                               String course, String institution, String companyName) {
            this(fullName, email, password, phone, role, bio, location, profileImage,
                    course, institution, companyName, null, null, null);
        }
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    /** Omitted/null fields are left unchanged. */
    public record UpdateStudentRequest(
            @Size(max = 100) String fullName, @Size(max = 20) String phone,
            @Size(max = 1000) String bio, @Size(max = 150) String course,
            @Size(max = 150) String institution, @Size(max = 150) String location,
            @Size(max = 500) String profileImage, Long courseId, Long residentialAreaId,
            @Size(max = 250) String streetAddress) {
        public UpdateStudentRequest(String fullName, String phone, String bio, String course,
                                    String institution, String location, String profileImage) {
            this(fullName, phone, bio, course, institution, location, profileImage, null, null, null);
        }
    }

    /** Omitted/null fields are left unchanged. */
    public record UpdateClientRequest(
            @Size(max = 100) String fullName, @Size(max = 20) String phone,
            @Size(max = 150) String companyName, @Size(max = 1000) String bio,
            @Size(max = 150) String location, @Size(max = 500) String profileImage) {
    }

    /** Replaces the whole set (skills or categories) with exactly these ids. */
    public record IdListRequest(@NotNull List<Long> ids) {
    }

    public record NameRequest(@NotBlank @Size(max = 100) String name, @Size(max = 500) String description) {
    }

    public record JobRequest(
            @NotNull Long categoryId,
            @NotBlank @Size(max = 150) String jobTitle,
            @Size(max = 500) String summary,
            @NotBlank String description,
            String responsibilities,
            @NotNull @Positive BigDecimal budget,
            Job.PaymentType paymentType,          // default FIXED
            @Positive Integer durationValue,
            Job.DurationUnit durationUnit,
            Job.WorkMode workMode,                // default REMOTE
            @Size(max = 150) String location,
            @NotNull LocalDate deadline,
            List<Long> skillIds) {                // null = leave unchanged on update
    }

    public record JobStatusRequest(@NotNull Job.JobStatus status) {
    }

    public record ApplyRequest(@NotNull Long jobId, @NotBlank String coverLetter,
                               @NotNull @Positive BigDecimal proposedRate) {
    }

    public record ReviewRequest(@NotNull Long assignmentId,
                                @NotNull @Min(1) @Max(5) Integer rating,
                                @NotBlank String comment) {
    }

    public record CheckoutRequest(@NotNull Long assignmentId, @NotNull Payment.PaymentPurpose purpose) {
    }

    /** POST every entry of fields to actionUrl (in a hidden form) to send the client to PayFast. */
    public record CheckoutResponse(String reference, String actionUrl, Map<String, String> fields) {
    }

    public record PaymentDto(Long paymentId, String reference, Long assignmentId,
                             Payment.PaymentPurpose purpose, BigDecimal baseAmount, BigDecimal feeRate,
                             BigDecimal amount, Payment.PaymentStatus status,
                             LocalDateTime createdAt, LocalDateTime paidAt) {
    }
}