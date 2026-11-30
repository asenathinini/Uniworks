package za.ac.cput.uniworksbackend.controller;

import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.CourseDto;
import za.ac.cput.uniworksbackend.dto.Dtos.ResidentialAreaDto;
import za.ac.cput.uniworksbackend.dto.Dtos.StudyFieldDto;
import za.ac.cput.uniworksbackend.repository.CourseRepository;
import za.ac.cput.uniworksbackend.repository.ResidentialAreaRepository;
import za.ac.cput.uniworksbackend.repository.StudyFieldRepository;

import java.util.List;

@RestController
@RequestMapping("/catalogue")
public class StudyCatalogueController {
    private final StudyFieldRepository fields;
    private final CourseRepository courses;
    private final ResidentialAreaRepository areas;

    public StudyCatalogueController(StudyFieldRepository fields, CourseRepository courses,
                                    ResidentialAreaRepository areas) {
        this.fields = fields;
        this.courses = courses;
        this.areas = areas;
    }

    @GetMapping("/study-fields")
    public List<StudyFieldDto> studyFields() {
        return fields.findByActiveTrueOrderByFieldNameAsc().stream()
                .map(f -> new StudyFieldDto(f.getStudyFieldId(), f.getFieldName())).toList();
    }

    @GetMapping("/study-fields/{studyFieldId}/courses")
    public List<CourseDto> courses(@PathVariable Long studyFieldId) {
        return courses.findByStudyField_StudyFieldIdAndActiveTrueOrderByCourseNameAsc(studyFieldId).stream()
                .map(c -> new CourseDto(c.getCourseId(), c.getStudyField().getStudyFieldId(),
                        c.getCourseName(), c.getQualificationCode())).toList();
    }

    @GetMapping("/residential-areas")
    public List<ResidentialAreaDto> residentialAreas() {
        return areas.findByActiveTrueAndCityOrderByAreaNameAsc("Cape Town").stream()
                .map(a -> new ResidentialAreaDto(a.getAreaId(), a.getAreaName(), "Cape Town")).toList();
    }
}
