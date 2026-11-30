package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "courses", uniqueConstraints = @UniqueConstraint(
        name = "uk_course_field_name", columnNames = {"study_field_id", "course_name"}))
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "study_field_id", nullable = false)
    private StudyField studyField;

    @Column(name = "course_name", nullable = false, length = 200)
    private String courseName;

    @Column(name = "qualification_code", length = 40)
    private String qualificationCode;

    @Column(nullable = false)
    private boolean active = true;

    protected Course() {}

    public Course(StudyField studyField, String courseName, String qualificationCode) {
        this.studyField = studyField;
        this.courseName = courseName;
        this.qualificationCode = qualificationCode;
        this.active = true;
    }

    public Long getCourseId() { return courseId; }
    public StudyField getStudyField() { return studyField; }
    public String getCourseName() { return courseName; }
    public String getQualificationCode() { return qualificationCode; }
    public boolean isActive() { return active; }
}
