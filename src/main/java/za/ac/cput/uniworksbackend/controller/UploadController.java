package za.ac.cput.uniworksbackend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import za.ac.cput.uniworksbackend.dto.Dtos.UploadResponse;
import za.ac.cput.uniworksbackend.security.AuthContext;
import za.ac.cput.uniworksbackend.security.AuthUser;
import za.ac.cput.uniworksbackend.service.ProfilePhotoService;

@RestController
@RequestMapping("/uniworks/upload")
public class UploadController {

    private final ProfilePhotoService images;

    public UploadController(ProfilePhotoService images) {
        this.images = images;
    }

    /** Multipart field "file" (JPEG or PNG). Returns {"url": "/uploads/profile-images/..."} to save with PUT /student|client/{id}. */
    @PostMapping(value = "/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResponse profileImage(@RequestParam("file") MultipartFile file) {
        AuthUser auth = AuthContext.require();
        return new UploadResponse(images.saveProfileImage(auth.id(), file));
    }
}
