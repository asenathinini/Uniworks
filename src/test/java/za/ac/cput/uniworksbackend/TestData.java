package za.ac.cput.uniworksbackend;

import za.ac.cput.uniworksbackend.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;


public final class TestData {

    private TestData() {
    }

    public static User user(Long id, User.UserRole role) {
        return new User.Builder().setId(id).setFullName("User " + id).setEmail("u" + id + "@mail.com")
                .setPasswordHash("hash").setRole(role).build();
    }

    public static Student student(Long id) {
        return new Student.Builder().setStudentId(id).setUser(user(id, User.UserRole.STUDENT))
                .setCourse("BSc IT").setInstitution("CPUT").build();
    }

    public static Client client(Long id) {
        return new Client.Builder().setClientId(id).setUser(user(id, User.UserRole.CLIENT))
                .setCompanyName("Acme").build();
    }

    public static Category category() {
        return new Category.Builder().setCategoryId(1L).setCategoryName("Design").build();
    }

    public static Job job(Long id, Client client, Job.JobStatus status) {
        return new Job.Builder().setJobId(id).setClient(client).setCategory(category())
                .setJobTitle("Logo").setDescription("Design a logo").setBudget(new BigDecimal("500"))
                .setPaymentType(Job.PaymentType.FIXED).setWorkMode(Job.WorkMode.REMOTE)
                .setDeadline(LocalDate.now().plusDays(7)).setStatus(status).build();
    }

    public static Application application(Long id, Job job, Student student, Application.ApplicationStatus status) {
        return new Application.Builder().setApplicationId(id).setJob(job).setStudent(student)
                .setCoverLetter("Hire me").setProposedRate(new BigDecimal("450")).setStatus(status).build();
    }

    public static JobAssignment assignment(Long id, Application application, JobAssignment.AssignmentStatus status) {
        return new JobAssignment.Builder().setAssignmentId(id).setApplication(application).setStatus(status).build();
    }
}