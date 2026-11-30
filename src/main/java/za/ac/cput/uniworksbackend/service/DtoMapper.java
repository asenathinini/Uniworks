package za.ac.cput.uniworksbackend.service;

import org.springframework.stereotype.Component;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.repository.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class DtoMapper {

    private final StudentSkillRepository studentSkills;
    private final StudentCategoryRepository studentCategories;
    private final JobSkillRepository jobSkills;
    private final ReviewRepository reviews;
    private final ApplicationRepository applications;
    private final JobAssignmentRepository assignments;

    public DtoMapper(StudentSkillRepository studentSkills,
                     StudentCategoryRepository studentCategories,
                     JobSkillRepository jobSkills,
                     ReviewRepository reviews,
                     ApplicationRepository applications,
                     JobAssignmentRepository assignments) {
        this.studentSkills = studentSkills;
        this.studentCategories = studentCategories;
        this.jobSkills = jobSkills;
        this.reviews = reviews;
        this.applications = applications;
        this.assignments = assignments;
    }

    public UserDto user(User u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getCreatedAt());
    }

    public SkillDto skill(Skill s) {
        return new SkillDto(s.getSkillId(), s.getSkillName(), s.getDescription());
    }

    public CategoryDto category(Category c) {
        return new CategoryDto(c.getCategoryId(), c.getCategoryName(), c.getDescription());
    }

    public StudentDto student(Student s) {
        return students(List.of(s)).get(0);
    }

    /**
     * Maps a whole page of students using a handful of queries (skills, categories, ratings)
     * instead of several queries per student.
     */
    public List<StudentDto> students(List<Student> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<Long> ids = list.stream().map(Student::getStudentId).toList();

        Map<Long, List<SkillDto>> skillsByStudent = new HashMap<>();
        for (StudentSkill x : studentSkills.findWithSkillByStudentIds(ids)) {
            skillsByStudent.computeIfAbsent(x.getId().getStudentId(), k -> new ArrayList<>()).add(skill(x.getSkill()));
        }
        Map<Long, List<CategoryDto>> categoriesByStudent = new HashMap<>();
        for (StudentCategory x : studentCategories.findWithCategoryByStudentIds(ids)) {
            categoriesByStudent.computeIfAbsent(x.getId().getStudentId(), k -> new ArrayList<>()).add(category(x.getCategory()));
        }
        Map<Long, Rating> ratings = ratings(reviews.ratingSummaryForStudents(ids));

        List<StudentDto> out = new ArrayList<>(list.size());
        for (Student s : list) {
            User u = s.getUser();
            Rating rating = ratings.get(s.getStudentId());
            out.add(new StudentDto(s.getStudentId(), u.getFullName(), u.getEmail(), u.getPhone(),
                    s.getBio(), s.getCourse(), s.getInstitution(), s.getLocation(), s.getProfileImage(),
                    skillsByStudent.getOrDefault(s.getStudentId(), List.of()),
                    categoriesByStudent.getOrDefault(s.getStudentId(), List.of()),
                    rating == null ? null : rating.average(), rating == null ? 0 : rating.count(),
                    s.getCreatedAt(),
                    s.getSelectedCourse() == null ? null : s.getSelectedCourse().getCourseId(),
                    s.getSelectedCourse() == null ? null : s.getSelectedCourse().getStudyField().getStudyFieldId(),
                    s.getSelectedCourse() == null ? null : s.getSelectedCourse().getStudyField().getFieldName(),
                    s.getResidentialArea() == null ? null : s.getResidentialArea().getAreaId(),
                    s.getResidentialArea() == null ? null : s.getResidentialArea().getAreaName(),
                    s.getStreetAddress(),
                    s.getSelectedCourse() == null || s.getResidentialArea() == null));
        }
        return out;
    }

    public ClientDto client(Client c) {
        User u = c.getUser();
        Rating rating = ratings(reviews.ratingSummaryForClients(List.of(c.getClientId()))).get(c.getClientId());
        return new ClientDto(c.getClientId(), u.getFullName(), u.getEmail(), u.getPhone(),
                c.getCompanyName(), c.getBio(), c.getLocation(), c.getProfileImage(),
                rating == null ? null : rating.average(), rating == null ? 0 : rating.count(), c.getCreatedAt());
    }

    public JobDto job(Job j) {
        return jobs(List.of(j)).get(0);
    }

    /** Maps a page of jobs using two extra queries in total (skills and application counts). */
    public List<JobDto> jobs(List<Job> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<Long> ids = list.stream().map(Job::getJobId).toList();

        Map<Long, List<SkillDto>> skillsByJob = new HashMap<>();
        for (JobSkill x : jobSkills.findWithSkillByJobIds(ids)) {
            skillsByJob.computeIfAbsent(x.getId().getJobId(), k -> new ArrayList<>()).add(skill(x.getSkill()));
        }
        Map<Long, Long> countByJob = new HashMap<>();
        for (Object[] row : applications.countByJobIds(ids)) {
            countByJob.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        List<JobDto> out = new ArrayList<>(list.size());
        for (Job j : list) {
            Client c = j.getClient();
            Category cat = j.getCategory();
            out.add(new JobDto(j.getJobId(), j.getJobReference(),
                    c.getClientId(), c.getUser().getFullName(), c.getCompanyName(),
                    cat.getCategoryId(), cat.getCategoryName(),
                    j.getJobTitle(), j.getSummary(), j.getDescription(), j.getResponsibilities(),
                    j.getBudget(), j.getPaymentType(), j.getDurationValue(), j.getDurationUnit(),
                    j.getWorkMode(), j.getLocation(), j.getDeadline(), j.getStatus(),
                    skillsByJob.getOrDefault(j.getJobId(), List.of()),
                    countByJob.getOrDefault(j.getJobId(), 0L),
                    j.getCreatedAt(), j.getUpdatedAt()));
        }
        return out;
    }

    public ApplicationDto application(Application a) {
        Job j = a.getJob();
        Client c = j.getClient();
        Student s = a.getStudent();
        Long assignmentId = a.getApplicationId() == null ? null
                : assignments.findByApplication_ApplicationId(a.getApplicationId())
                  .map(JobAssignment::getAssignmentId).orElse(null);
        return new ApplicationDto(a.getApplicationId(), j.getJobId(), j.getJobTitle(),
                c.getClientId(), c.getUser().getFullName(),
                s.getStudentId(), s.getUser().getFullName(),
                a.getCoverLetter(), a.getProposedRate(), a.getStatus(), a.getAppliedAt(), assignmentId);
    }

    /** Maps many applications using ONE query to find which of them already have an assignment. */
    public List<ApplicationDto> applications(List<Application> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<Long> ids = list.stream().map(Application::getApplicationId).toList();
        Map<Long, Long> assignmentByApplication = new HashMap<>();
        for (JobAssignment x : assignments.findByApplication_ApplicationIdIn(ids)) {
            assignmentByApplication.put(x.getApplication().getApplicationId(), x.getAssignmentId());
        }
        List<ApplicationDto> out = new ArrayList<>(list.size());
        for (Application a : list) {
            Job j = a.getJob();
            Client c = j.getClient();
            Student s = a.getStudent();
            out.add(new ApplicationDto(a.getApplicationId(), j.getJobId(), j.getJobTitle(),
                    c.getClientId(), c.getUser().getFullName(),
                    s.getStudentId(), s.getUser().getFullName(),
                    a.getCoverLetter(), a.getProposedRate(), a.getStatus(), a.getAppliedAt(),
                    assignmentByApplication.get(a.getApplicationId())));
        }
        return out;
    }

    public AssignmentDto assignment(JobAssignment x) {
        Application a = x.getApplication();
        Job j = a.getJob();
        Client c = j.getClient();
        Student s = a.getStudent();
        return new AssignmentDto(x.getAssignmentId(), a.getApplicationId(), j.getJobId(), j.getJobTitle(),
                c.getClientId(), c.getUser().getFullName(),
                s.getStudentId(), s.getUser().getFullName(),
                a.getProposedRate(), x.getStatus(), x.getAssignedAt(), x.getCompletedAt());
    }

    public PaymentDto payment(Payment p) {
        return new PaymentDto(p.getPaymentId(), p.getReference(),
                p.getAssignment() != null ? p.getAssignment().getAssignmentId() : null,
                p.getPurpose(), p.getBaseAmount(), p.getFeeRate(), p.getAmount(),
                p.getStatus(), p.getCreatedAt(), p.getPaidAt());
    }

    public ReviewDto review(Review r) {
        return new ReviewDto(r.getReviewId(), r.getAssignment().getAssignmentId(),
                r.getReviewer().getId(), r.getReviewer().getFullName(),
                r.getRating(), r.getComment(), r.getCreatedAt());
    }

    private record Rating(Double average, int count) {
    }

    /** Turns rows of [id, average, count] into a lookup, rounding the average to one decimal. */
    private static Map<Long, Rating> ratings(List<Object[]> rows) {
        Map<Long, Rating> out = new HashMap<>();
        for (Object[] row : rows) {
            double avg = ((Number) row[1]).doubleValue();
            out.put(((Number) row[0]).longValue(),
                    new Rating(Math.round(avg * 10.0) / 10.0, ((Number) row[2]).intValue()));
        }
        return out;
    }
}

