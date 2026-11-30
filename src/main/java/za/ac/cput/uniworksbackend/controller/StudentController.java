package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.ContactAccessService;
import za.ac.cput.uniworksbackend.service.ProfileService;
import za.ac.cput.uniworksbackend.service.ReviewFlowService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/student")
public class StudentController {

    private final ProfileService profiles;
    private final ReviewFlowService reviews;
    private final ContactAccessService contacts;

    public StudentController(ProfileService profiles, ReviewFlowService reviews, ContactAccessService contacts) {
        this.profiles = profiles;
        this.reviews = reviews;
        this.contacts = contacts;
    }

    @GetMapping
    public PageResponse<StudentDto> search(@RequestParam(required = false) String q,
                                           @RequestParam(required = false) Long categoryId,
                                           @RequestParam(required = false) Long skillId,
                                           @RequestParam(required = false) String sort,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "12") int size) {
        return contacts.protect(profiles.searchStudents(q, categoryId, skillId, sort, page, size), AuthContext.require());
    }

    @GetMapping("/{id}")
    public StudentDto get(@PathVariable Long id) {
        return contacts.protect(profiles.getStudent(id), AuthContext.require());
    }

    @PutMapping("/{id}")
    public StudentDto update(@PathVariable Long id, @Valid @RequestBody UpdateStudentRequest request) {
        return profiles.updateStudent(id, request, AuthContext.require());
    }

    @PutMapping("/{id}/skills")
    public StudentDto setSkills(@PathVariable Long id, @Valid @RequestBody IdListRequest request) {
        return profiles.setStudentSkills(id, request.ids(), AuthContext.require());
    }

    @PutMapping("/{id}/categories")
    public StudentDto setCategories(@PathVariable Long id, @Valid @RequestBody IdListRequest request) {
        return profiles.setStudentCategories(id, request.ids(), AuthContext.require());
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewDto> reviews(@PathVariable Long id) {
        AuthContext.require();
        return reviews.receivedBy(id);
    }
}