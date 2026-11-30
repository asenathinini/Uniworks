package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.ReviewFlowService;

@RestController
@RequestMapping("/uniworks/review")
public class ReviewController {

    private final ReviewFlowService service;

    public ReviewController(ReviewFlowService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto create(@Valid @RequestBody ReviewRequest request) {
        return service.create(request, AuthContext.require());
    }
}
