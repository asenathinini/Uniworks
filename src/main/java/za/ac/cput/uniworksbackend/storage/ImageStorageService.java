package za.ac.cput.uniworksbackend.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import za.ac.cput.uniworksbackend.exception.ApiException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class ImageStorageService {

    private static final Logger log = LoggerFactory.getLogger(ImageStorageService.class);

    /** What gets stored in the database (relative, so it survives a host/port change). */
    public static final String URL_PREFIX = "/uploads/profiles/";

    private final Path root;

    public ImageStorageService(@Value("${uniworks.upload-dir:./uploads}") String uploadDir) {
        this.root = Path.of(uploadDir, "profiles").toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create upload directory: " + root, e);
        }
    }

    /** Validates and saves the image; returns the relative path to store in profileImage. */
    public String store(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("No file selected");
        }
        if (file.getSize() > ImageValidator.MAX_BYTES) {
            throw ApiException.badRequest("Image exceeds the 5MB limit");
        }
        try {
            byte[] bytes = file.getBytes();
            String ext = ImageValidator.extensionFor(bytes);
            if (ext == null) {
                throw ApiException.badRequest("Only JPEG, PNG or WebP images are allowed");
            }
            String name = userId + "-" + UUID.randomUUID() + "." + ext;
            Files.write(root.resolve(name), bytes);
            return URL_PREFIX + name;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save uploaded image", e);
        }
    }

    /** Best-effort delete. Only removes files owned by this user; ignores external URLs (demo photos). */
    public void delete(String path, Long userId) {
        if (path == null || userId == null || !path.startsWith(URL_PREFIX + userId + "-")) {
            return;
        }
        Path target = root.resolve(path.substring(URL_PREFIX.length())).normalize();
        if (!target.startsWith(root)) {
            return; // path-traversal guard
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Could not delete image file {}", target, e);
        }
    }
}
