package za.ac.cput.uniworksbackend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.uniworksbackend.domain.JobAssignment.AssignmentStatus;
import za.ac.cput.uniworksbackend.dto.Dtos.ClientDto;
import za.ac.cput.uniworksbackend.dto.Dtos.PageResponse;
import za.ac.cput.uniworksbackend.dto.Dtos.StudentDto;
import za.ac.cput.uniworksbackend.repository.JobAssignmentRepository;
import za.ac.cput.uniworksbackend.security.AuthUser;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Email and phone are only shown to the profile owner, an admin, or the other side of a job whose
 * acceptance fee has been paid. Everyone else gets them as null, so the platform cannot be bypassed
 * simply by looking up a student's number before paying.
 */
@Service
public class ContactAccessService {

    /** Assignment states that exist only after the acceptance fee was paid. */
    static final Collection<AssignmentStatus> FEE_PAID = List.of(
            AssignmentStatus.IN_PROGRESS, AssignmentStatus.AWAITING_COMPLETION_PAYMENT, AssignmentStatus.COMPLETED);

    private final JobAssignmentRepository assignments;

    public ContactAccessService(JobAssignmentRepository assignments) {
        this.assignments = assignments;
    }

    @Transactional(readOnly = true)
    public StudentDto protect(StudentDto student, AuthUser viewer) {
        boolean visible = viewer.isAdmin()
                || (viewer.isStudent() && viewer.id().equals(student.studentId()))
                || (viewer.isClient() && assignments.existsContactAccess(viewer.id(), student.studentId(), FEE_PAID));
        return visible ? student : hide(student);
    }

    @Transactional(readOnly = true)
    public ClientDto protect(ClientDto client, AuthUser viewer) {
        boolean visible = viewer.isAdmin()
                || (viewer.isClient() && viewer.id().equals(client.clientId()))
                || (viewer.isStudent() && assignments.existsContactAccess(client.clientId(), viewer.id(), FEE_PAID));
        return visible ? client : hide(client);
    }

    /** Search results: one query tells us which students this client has paid for. */
    @Transactional(readOnly = true)
    public PageResponse<StudentDto> protect(PageResponse<StudentDto> page, AuthUser viewer) {
        if (viewer.isAdmin()) {
            return page;
        }
        Set<Long> visibleIds = new HashSet<>();
        if (viewer.isStudent()) {
            visibleIds.add(viewer.id());
        } else if (viewer.isClient()) {
            visibleIds.addAll(assignments.findContactableStudentIds(viewer.id(), FEE_PAID));
        }
        List<StudentDto> items = page.items().stream()
                .map(s -> visibleIds.contains(s.studentId()) ? s : hide(s))
                .toList();
        return new PageResponse<>(items, page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    private static StudentDto hide(StudentDto s) {
        return new StudentDto(
                s.studentId(),
                s.fullName(),
                null,
                null,
                s.bio(),
                s.course(),
                s.institution(),
                s.location(),
                s.profileImage(),
                s.skills(),
                s.categories(),
                s.averageRating(),
                s.reviewCount(),
                s.createdAt(),
                s.courseId(),
                s.studyFieldId(),
                s.studyField(),
                s.residentialAreaId(),
                s.residentialArea(),
                s.streetAddress(),
                s.needsStudyDetails()
        );
    }

    private static ClientDto hide(ClientDto c) {
        return new ClientDto(c.clientId(), c.fullName(), null, null, c.companyName(), c.bio(), c.location(),
                c.profileImage(), c.averageRating(), c.reviewCount(), c.createdAt());
    }
}
