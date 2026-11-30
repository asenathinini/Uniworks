package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.ApplicationFlowService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/application")
public class ApplicationController {

    private final ApplicationFlowService service;

    public ApplicationController(ApplicationFlowService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDto apply(@Valid @RequestBody ApplyRequest request) {
        return service.apply(request, AuthContext.require());
    }


    @GetMapping("/mine")
    public List<ApplicationDto> mine() {
        return service.myApplications(AuthContext.require());
    }

    @GetMapping("/{id}")
    public ApplicationDto get(@PathVariable Long id) {
        return service.getApplication(id, AuthContext.require());
    }

    @PutMapping("/{id}/withdraw")
    public ApplicationDto withdraw(@PathVariable Long id) {
        return service.withdraw(id, AuthContext.require());
    }

    @PutMapping("/{id}/reject")
    public ApplicationDto reject(@PathVariable Long id) {
        return service.reject(id, AuthContext.require());
    }

    /** Accepting creates the assignment and returns it. */
    @PutMapping("/{id}/accept")
    public AssignmentDto accept(@PathVariable Long id) {
        return service.accept(id, AuthContext.require());
    }
}
