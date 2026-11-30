package za.ac.cput.uniworksbackend.controller;

import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.ApplicationFlowService;
import za.ac.cput.uniworksbackend.service.ReviewFlowService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/job-assignment")
public class JobAssignmentController {

    private final ApplicationFlowService service;
    private final ReviewFlowService reviews;

    public JobAssignmentController(ApplicationFlowService service, ReviewFlowService reviews) {
        this.service = service;
        this.reviews = reviews;
    }


    @GetMapping("/mine")
    public List<AssignmentDto> mine() {
        return service.myAssignments(AuthContext.require());
    }

    @GetMapping("/{id}")
    public AssignmentDto get(@PathVariable Long id) {
        return service.getAssignment(id, AuthContext.require());
    }

    @PutMapping("/{id}/complete")
    public AssignmentDto complete(@PathVariable Long id) {
        return service.complete(id, AuthContext.require());
    }

    @PutMapping("/{id}/cancel")
    public AssignmentDto cancel(@PathVariable Long id) {
        return service.cancel(id, AuthContext.require());
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewDto> reviews(@PathVariable Long id) {
        return reviews.forAssignment(id, AuthContext.require());
    }
}