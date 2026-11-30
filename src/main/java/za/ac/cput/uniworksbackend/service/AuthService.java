package za.ac.cput.uniworksbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.Client;
import za.ac.cput.uniworksbackend.domain.Student;
import za.ac.cput.uniworksbackend.domain.User;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.ClientRepository;
import za.ac.cput.uniworksbackend.repository.StudentRepository;
import za.ac.cput.uniworksbackend.repository.UserRepository;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.repository.CourseRepository;
import za.ac.cput.uniworksbackend.repository.ResidentialAreaRepository;
import za.ac.cput.uniworksbackend.domain.Course;
import za.ac.cput.uniworksbackend.domain.ResidentialArea;
import za.ac.cput.uniworksbackend.service.ProfilePhotoService;
import za.ac.cput.uniworksbackend.domain.JobAssignment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import za.ac.cput.uniworksbackend.security.AuthUser;
import za.ac.cput.uniworksbackend.security.TokenService;
import za.ac.cput.uniworksbackend.util.Helper;

@Service
public class AuthService {

    private final UserRepository users;
    private final StudentRepository students;
    private final ClientRepository clients;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final DtoMapper mapper;
    private final JobAssignmentRepository assignments;
    private final ProfilePhotoService profilePhotos;
    private final CourseRepository courses;
    private final ResidentialAreaRepository residentialAreas;

    @Autowired
    public AuthService(UserRepository users, StudentRepository students, ClientRepository clients,
                       PasswordEncoder encoder, TokenService tokens, DtoMapper mapper,
                       JobAssignmentRepository assignments, ProfilePhotoService profilePhotos,
                       CourseRepository courses, ResidentialAreaRepository residentialAreas) {
        this.users = users;
        this.students = students;
        this.clients = clients;
        this.encoder = encoder;
        this.tokens = tokens;
        this.mapper = mapper;
        this.assignments = assignments;
        this.profilePhotos = profilePhotos;
        this.courses = courses;
        this.residentialAreas = residentialAreas;
    }

    public AuthService(UserRepository users, StudentRepository students, ClientRepository clients,
                       PasswordEncoder encoder, TokenService tokens, DtoMapper mapper,
                       JobAssignmentRepository assignments, ProfilePhotoService profilePhotos) {
        this(users, students, clients, encoder, tokens, mapper, assignments, profilePhotos, null, null);
    }

    public AuthService(UserRepository users, StudentRepository students, ClientRepository clients,
                       PasswordEncoder encoder, TokenService tokens, DtoMapper mapper) {
        this(users, students, clients, encoder, tokens, mapper, null, null, null, null);
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (r.role() == User.UserRole.ADMIN) {
            throw ApiException.forbidden("Administrator accounts cannot be created through registration");
        }
        String email = r.email().trim().toLowerCase();
        if (r.role() == User.UserRole.STUDENT && !Helper.isCputStudentEmail(email)) {
            throw ApiException.badRequest(
                    "Students must register with their CPUT student email, e.g. 220454817@mycput.ac.za");
        }
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        Course selectedCourse = null;
        ResidentialArea selectedArea = null;
        if (r.role() == User.UserRole.STUDENT) {
            if (Helper.isNullOrEmpty(r.institution())) {
                throw ApiException.badRequest("institution is required for students");
            }
            if (courses != null && residentialAreas != null) {
                if (r.courseId() == null || r.residentialAreaId() == null) {
                    throw ApiException.badRequest("Select your CPUT study course and residential area");
                }
                selectedCourse = courses.findById(r.courseId())
                        .filter(Course::isActive)
                        .orElseThrow(() -> ApiException.badRequest("Select a valid course"));
                selectedArea = residentialAreas.findByAreaIdAndActiveTrue(r.residentialAreaId())
                        .orElseThrow(() -> ApiException.badRequest("Select a valid Cape Town residential area"));
            } else if (Helper.isNullOrEmpty(r.course())) {
                throw ApiException.badRequest("course is required for students");
            }
        }

        User user = users.save(new User.Builder()
                .setFullName(r.fullName().trim())
                .setEmail(email)
                .setPasswordHash(encoder.encode(r.password()))
                .setPhone(r.phone())
                .setRole(r.role())
                .build());

        if (r.role() == User.UserRole.STUDENT) {
            students.save(new Student.Builder()
                    .setUser(user)
                    .setBio(r.bio())
                    .setCourse(selectedCourse != null ? selectedCourse.getCourseName() : r.course().trim())
                    .setSelectedCourse(selectedCourse)
                    .setInstitution(r.institution().trim())
                    .setLocation(selectedArea != null ? selectedArea.getAreaName() : r.location())
                    .setResidentialArea(selectedArea)
                    .setStreetAddress(r.streetAddress())
                    .setProfileImage(r.profileImage())
                    .build());
        } else {
            clients.save(new Client.Builder()
                    .setUser(user)
                    .setCompanyName(r.companyName())
                    .setBio(r.bio())
                    .setLocation(r.location())
                    .setProfileImage(r.profileImage())
                    .build());
        }
        return response(user, true);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        User user = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!encoder.matches(r.password(), user.getPasswordHash()) || user.isDeleted() || user.isSuspended()) {
            throw ApiException.unauthorized("Invalid email or password");
        }
        return response(user, true);
    }

    @Transactional(readOnly = true)
    public AuthResponse me(AuthUser auth) {
        User user = users.findById(auth.id())
                .orElseThrow(() -> ApiException.unauthorized("Account no longer exists"));
        if (user.isDeleted() || user.isSuspended()) {
            throw ApiException.forbidden("This account is suspended, deleted or unavailable");
        }
        return response(user, false);
    }

    @Transactional
    public void deleteMyAccount(AuthUser auth) {
        User user = users.findById(auth.id())
                .orElseThrow(() -> ApiException.notFound("Account not found"));
        if (user.getRole() == User.UserRole.ADMIN) {
            throw ApiException.badRequest("Administrator accounts cannot be deleted through self-service");
        }
        if (user.isDeleted()) {
            return;
        }

        List<JobAssignment.AssignmentStatus> activeStatuses = List.of(
                JobAssignment.AssignmentStatus.PENDING_PAYMENT,
                JobAssignment.AssignmentStatus.IN_PROGRESS,
                JobAssignment.AssignmentStatus.AWAITING_COMPLETION_PAYMENT);
        boolean needsResolution = assignments.countActiveAssignmentsForUser(user.getId(), activeStatuses) > 0;

        if (user.getRole() == User.UserRole.STUDENT) {
            students.findById(user.getId()).ifPresent(profile -> {
                profilePhotos.deleteIfOwnedBy(profile.getProfileImage(), user.getId());
                students.save(new Student.Builder().copy(profile)
                        .setBio(null).setCourse(null).setInstitution(null).setLocation(null).setProfileImage(null).build());
            });
        } else if (user.getRole() == User.UserRole.CLIENT) {
            clients.findById(user.getId()).ifPresent(profile -> {
                profilePhotos.deleteIfOwnedBy(profile.getProfileImage(), user.getId());
                clients.save(new Client.Builder().copy(profile)
                        .setCompanyName(null).setBio(null).setLocation(null).setProfileImage(null).build());
            });
        }

        users.save(new User.Builder().copy(user)
                .setFullName("Former UniWorks member")
                .setEmail("deleted-" + user.getId() + "@deleted.uniworks.invalid")
                .setPasswordHash(encoder.encode(UUID.randomUUID().toString()))
                .setPhone(null)
                .setDeleted(true)
                .setDeletedAt(LocalDateTime.now())
                .setDeletionNeedsResolution(needsResolution)
                .build());
    }

    private AuthResponse response(User user, boolean withToken) {
        String token = withToken ? tokens.issue(user.getId(), user.getRole()) : null;
        StudentDto student = null;
        ClientDto client = null;
        if (user.getRole() == User.UserRole.STUDENT) {
            student = students.findById(user.getId()).map(mapper::student).orElse(null);
        } else if (user.getRole() == User.UserRole.CLIENT) {
            client = clients.findById(user.getId()).map(mapper::client).orElse(null);
        } // ADMIN has no student/client profile
        return new AuthResponse(token, mapper.user(user), student, client);
    }
}
