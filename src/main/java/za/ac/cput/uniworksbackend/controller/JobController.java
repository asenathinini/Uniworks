package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.JobBoardService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/job")
public class JobController {

    private final JobBoardService service;

    public JobController(JobBoardService service) {
        this.service = service;
    }


    @GetMapping
    public PageResponse<JobDto> search(@RequestParam(required = false) Job.JobStatus status,
                                       @RequestParam(required = false) Long categoryId,
                                       @RequestParam(required = false) Job.WorkMode workMode,
                                       @RequestParam(required = false) String q,
                                       @RequestParam(required = false) Long clientId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "12") int size) {
        return service.search(status, categoryId, workMode, q, clientId, page, size);
    }

    @GetMapping("/{id}")
    public JobDto get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobDto create(@Valid @RequestBody JobRequest request) {
        return service.create(request, AuthContext.require());
    }

    @PutMapping("/{id}")
    public JobDto update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return service.update(id, request, AuthContext.require());
    }

    @PutMapping("/{id}/status")
    public JobDto changeStatus(@PathVariable Long id, @Valid @RequestBody JobStatusRequest request) {
        return service.changeStatus(id, request.status(), AuthContext.require());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id, AuthContext.require());
    }


    @GetMapping("/{id}/applications")
    public List<ApplicationDto> applications(@PathVariable Long id) {
        return service.applicationsFor(id, AuthContext.require());
    }
}

