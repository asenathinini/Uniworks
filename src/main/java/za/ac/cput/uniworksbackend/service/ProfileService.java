package za.ac.cput.uniworksbackend.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.exception.ApiException;
import za.ac.cput.uniworksbackend.repository.*;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Student and client profiles, plus a student's skills and categories. */
@Service
public class ProfileService {

    private final StudentRepository students;
    private final ClientRepository clients;
    private final UserRepository users;
    private final SkillRepository skills;
    private final CategoryRepository categories;
    private final StudentSkillRepository studentSkills;
    private final StudentCategoryRepository studentCategories;
    private final DtoMapper mapper;
    private final ProfilePhotoService images;
    private final CourseRepository courses;
    private final ResidentialAreaRepository residentialAreas;

    public ProfileService(StudentRepository students, ClientRepository clients, UserRepository users,
                          SkillRepository skills, CategoryRepository categories,
                          StudentSkillRepository studentSkills, StudentCategoryRepository studentCategories,
                          DtoMapper mapper, ProfilePhotoService images,
                          CourseRepository courses, ResidentialAreaRepository residentialAreas) {
        this.students = students;
        this.clients = clients;
        this.users = users;
        this.skills = skills;
        this.categories = categories;
        this.studentSkills = studentSkills;
        this.studentCategories = studentCategories;
        this.mapper = mapper;
        this.images = images;
        this.courses = courses;
        this.residentialAreas = residentialAreas;
    }

    // ------------------------------------------------------------------ students

    @Transactional(readOnly = true)
    public PageResponse<StudentDto> searchStudents(String q, Long categoryId, Long skillId, int page, int size) {
        return searchStudents(q, categoryId, skillId, null, page, size);
    }

    /**
     * @param sort "rating" = highest average rating first (then most reviews, then newest; students without
     *             reviews last); anything else = newest first.
     */
    @Transactional(readOnly = true)
    public PageResponse<StudentDto> searchStudents(String q, Long categoryId, Long skillId, String sort,
                                                   int page, int size) {
        boolean byRating = "rating".equalsIgnoreCase(sort);
        Specification<Student> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isFalse(root.get("user").get("deleted")));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.<String>get("course")), like),
                        cb.like(cb.lower(root.<String>get("institution")), like),
                        cb.like(cb.lower(root.<String>get("bio")), like),
                        cb.like(cb.lower(root.get("user").<String>get("fullName")), like)));
            }
            if (skillId != null) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<StudentSkill> ss = sub.from(StudentSkill.class);
                sub.select(ss.get("student").<Long>get("studentId"))
                        .where(cb.equal(ss.get("skill").get("skillId"), skillId));
                p.add(root.get("studentId").in(sub));
            }
            if (categoryId != null) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<StudentCategory> sc = sub.from(StudentCategory.class);
                sub.select(sc.get("student").<Long>get("studentId"))
                        .where(cb.equal(sc.get("category").get("categoryId"), categoryId));
                p.add(root.get("studentId").in(sub));
            }
            if (byRating && !Long.class.equals(query.getResultType())) {   // not for the "how many rows" count query
                Subquery<Double> avg = query.subquery(Double.class);
                Root<Review> r1 = avg.from(Review.class);
                avg.select(cb.avg(r1.<Integer>get("rating"))).where(reviewAboutStudent(cb, r1, root));

                Subquery<Long> count = query.subquery(Long.class);
                Root<Review> r2 = count.from(Review.class);
                count.select(cb.count(r2)).where(reviewAboutStudent(cb, r2, root));

                query.orderBy(cb.desc(avg), cb.desc(count), cb.desc(root.get("createdAt")));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        // For "rating" the order is set inside the specification, so the pageable itself must not sort.
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                byRating ? Sort.unsorted() : Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Student> result = students.findAll(spec, pageable);
        return PageResponse.from(new PageImpl<>(mapper.students(result.getContent()), pageable, result.getTotalElements()));
    }

    @Transactional(readOnly = true)
    public StudentDto getStudent(Long id) {
        return mapper.student(findStudent(id));
    }

    @Transactional
    public StudentDto updateStudent(Long id, UpdateStudentRequest r, AuthUser auth) {
        requireSelf(id, auth, User.UserRole.STUDENT);
        images.validateReference(r.profileImage());
        Student s = findStudent(id);
        String oldImage = s.getProfileImage();
        updateUser(s.getUser(), r.fullName(), r.phone());
        Course selectedCourse = s.getSelectedCourse();
        ResidentialArea selectedArea = s.getResidentialArea();
        if (r.courseId() != null) {
            selectedCourse = courses.findById(r.courseId())
                    .filter(Course::isActive)
                    .orElseThrow(() -> ApiException.badRequest("Select a valid course"));
        }
        if (r.residentialAreaId() != null) {
            selectedArea = residentialAreas.findByAreaIdAndActiveTrue(r.residentialAreaId())
                    .orElseThrow(() -> ApiException.badRequest("Select a valid Cape Town residential area"));
        }
        Student updated = students.save(new Student.Builder().copy(Hibernate.unproxy(s, Student.class))
                .setBio(pick(r.bio(), s.getBio()))
                .setCourse(selectedCourse != null ? selectedCourse.getCourseName() : pick(r.course(), s.getCourse()))
                .setSelectedCourse(selectedCourse)
                .setInstitution(pick(r.institution(), s.getInstitution()))
                .setLocation(selectedArea != null ? selectedArea.getAreaName() : pick(r.location(), s.getLocation()))
                .setResidentialArea(selectedArea)
                .setStreetAddress(pick(r.streetAddress(), s.getStreetAddress()))
                .setProfileImage(pick(r.profileImage(), s.getProfileImage()))
                .build());
        removeReplacedPhoto(oldImage, r.profileImage(), id);
        return mapper.student(updated);
    }

    @Transactional
    public StudentDto setStudentSkills(Long id, List<Long> skillIds, AuthUser auth) {
        requireSelf(id, auth, User.UserRole.STUDENT);
        Student s = findStudent(id);
        Set<Long> wanted = new LinkedHashSet<>(skillIds);
        List<Skill> found = skills.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw ApiException.badRequest("One or more skill ids do not exist");
        }
        List<StudentSkill> existing = studentSkills.findByStudent_StudentId(id);
        Set<Long> existingIds = existing.stream().map(x -> x.getSkill().getSkillId()).collect(Collectors.toSet());
        studentSkills.deleteAll(existing.stream()
                .filter(x -> !wanted.contains(x.getSkill().getSkillId())).toList());
        studentSkills.saveAll(found.stream()
                .filter(sk -> !existingIds.contains(sk.getSkillId()))
                .map(sk -> new StudentSkill.Builder()
                        .setId(new StudentSkill.StudentSkillId(id, sk.getSkillId()))
                        .setStudent(s).setSkill(sk).build())
                .toList());
        return mapper.student(s);
    }

    @Transactional
    public StudentDto setStudentCategories(Long id, List<Long> categoryIds, AuthUser auth) {
        requireSelf(id, auth, User.UserRole.STUDENT);
        Student s = findStudent(id);
        Set<Long> wanted = new LinkedHashSet<>(categoryIds);
        List<Category> found = categories.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw ApiException.badRequest("One or more category ids do not exist");
        }
        List<StudentCategory> existing = studentCategories.findByStudent_StudentId(id);
        Set<Long> existingIds = existing.stream().map(x -> x.getCategory().getCategoryId()).collect(Collectors.toSet());
        studentCategories.deleteAll(existing.stream()
                .filter(x -> !wanted.contains(x.getCategory().getCategoryId())).toList());
        studentCategories.saveAll(found.stream()
                .filter(c -> !existingIds.contains(c.getCategoryId()))
                .map(c -> new StudentCategory.Builder()
                        .setId(new StudentCategory.StudentCategoryId(id, c.getCategoryId()))
                        .setStudent(s).setCategory(c).build())
                .toList());
        return mapper.student(s);
    }

    // ------------------------------------------------------------------ clients

    @Transactional(readOnly = true)
    public ClientDto getClient(Long id) {
        return mapper.client(findClient(id));
    }

    @Transactional
    public ClientDto updateClient(Long id, UpdateClientRequest r, AuthUser auth) {
        requireSelf(id, auth, User.UserRole.CLIENT);
        images.validateReference(r.profileImage());
        Client c = findClient(id);
        String oldImage = c.getProfileImage();
        updateUser(c.getUser(), r.fullName(), r.phone());
        Client updated = clients.save(new Client.Builder().copy(Hibernate.unproxy(c, Client.class))
                .setCompanyName(pick(r.companyName(), c.getCompanyName()))
                .setBio(pick(r.bio(), c.getBio()))
                .setLocation(pick(r.location(), c.getLocation()))
                .setProfileImage(pick(r.profileImage(), c.getProfileImage()))
                .build());
        removeReplacedPhoto(oldImage, r.profileImage(), id);
        return mapper.client(updated);
    }

    // ------------------------------------------------------------------ helpers

    private Student findStudent(Long id) {
        Student student = students.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (student.getUser().isDeleted()) {
            throw ApiException.notFound("Student not found");
        }
        return student;
    }

    private Client findClient(Long id) {
        Client client = clients.findById(id).orElseThrow(() -> ApiException.notFound("Client not found"));
        if (client.getUser().isDeleted()) {
            throw ApiException.notFound("Client not found");
        }
        return client;
    }

    private void requireSelf(Long id, AuthUser auth, User.UserRole role) {
        if (auth.role() != role || !auth.id().equals(id)) {
            throw ApiException.forbidden("You can only change your own profile");
        }
    }

    private void updateUser(User u, String fullName, String phone) {
        users.save(new User.Builder().copy(Hibernate.unproxy(u, User.class))
                .setFullName(fullName != null && !fullName.isBlank() ? fullName.trim() : u.getFullName())
                .setPhone(pick(phone, u.getPhone()))
                .build());
    }

    /** When the profile photo changes, delete the old uploaded file so the folder does not fill up. */
    private void removeReplacedPhoto(String oldImage, String requested, Long userId) {
        if (requested != null && !requested.equals(oldImage)) {
            images.deleteIfOwnedBy(oldImage, userId);
        }
    }

    /** A review the student received: on one of their applications, written by someone else. */
    private static Predicate reviewAboutStudent(CriteriaBuilder cb, Root<Review> r, Root<Student> student) {
        return cb.and(
                cb.equal(r.get("assignment").get("application").get("student"), student),
                cb.notEqual(r.get("reviewer").get("id"), student.get("studentId")));
    }

    private static String pick(String value, String current) {
        return value != null ? value : current;
    }
}
