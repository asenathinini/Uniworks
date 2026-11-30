package za.ac.cput.uniworksbackend.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import za.ac.cput.uniworksbackend.domain.Job;
import za.ac.cput.uniworksbackend.dto.Dtos.*;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.service.ContactAccessService;
import za.ac.cput.uniworksbackend.service.JobBoardService;
import za.ac.cput.uniworksbackend.service.ProfileService;
import za.ac.cput.uniworksbackend.service.ReviewFlowService;

import java.util.List;

@RestController
@RequestMapping("/uniworks/client")
public class ClientController {

    private final ProfileService profiles;
    private final JobBoardService jobs;
    private final ReviewFlowService reviews;
    private final ContactAccessService contacts;

    public ClientController(ProfileService profiles, JobBoardService jobs, ReviewFlowService reviews,
                            ContactAccessService contacts) {
        this.profiles = profiles;
        this.jobs = jobs;
        this.reviews = reviews;
        this.contacts = contacts;
    }

    @GetMapping("/{id}")
    public ClientDto get(@PathVariable Long id) {
        return contacts.protect(profiles.getClient(id), AuthContext.require());
    }

    @PutMapping("/{id}")
    public ClientDto update(@PathVariable Long id, @Valid @RequestBody UpdateClientRequest request) {
        return profiles.updateClient(id, request, AuthContext.require());
    }


    @GetMapping("/{id}/jobs")
    public PageResponse<JobDto> jobs(@PathVariable Long id,
                                     @RequestParam(required = false) Job.JobStatus status,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "12") int size) {
        AuthContext.require();
        return jobs.search(status, null, null, null, id, page, size);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewDto> reviews(@PathVariable Long id) {
        AuthContext.require();
        return reviews.receivedBy(id);
    }
}