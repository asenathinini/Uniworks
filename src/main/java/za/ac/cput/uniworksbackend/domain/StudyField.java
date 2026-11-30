package za.ac.cput.uniworksbackend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "study_fields")
public class StudyField {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "study_field_id")
    private Long studyFieldId;

    @Column(name = "field_name", nullable = false, unique = true, length = 150)
    private String fieldName;

    @Column(nullable = false)
    private boolean active = true;

    protected StudyField() {}

    public StudyField(String fieldName) {
        this.fieldName = fieldName;
        this.active = true;
    }

    public Long getStudyFieldId() { return studyFieldId; }
    public String getFieldName() { return fieldName; }
    public boolean isActive() { return active; }
}
