package za.ac.cput.uniworksbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import za.ac.cput.uniworksbackend.exception.ApiException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ProfilePhotoServiceTest {

    @TempDir
    Path tmp;

    private ProfilePhotoService service;

    @BeforeEach
    void setUp() {
        service = new ProfilePhotoService(tmp.toString());
    }

    private static byte[] image(String format, int w, int h) throws IOException {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }

    private static MockMultipartFile file(String name, String type, byte[] bytes) {
        return new MockMultipartFile("file", name, type, bytes);
    }

    private Path saved(String url) {
        return tmp.resolve("profile-images").resolve(url.substring(ProfilePhotoService.URL_PREFIX.length()));
    }

    @Test
    void largeJpegIsShrunkTo512AndSavedUnderOwnersId() throws IOException {
        String url = service.saveProfileImage(7L, file("me.jpg", "image/jpeg", image("jpg", 2000, 1000)));

        assertTrue(url.startsWith(ProfilePhotoService.URL_PREFIX + "7-"));
        assertTrue(url.endsWith(".jpg"));
        BufferedImage out = ImageIO.read(saved(url).toFile());
        assertEquals(512, out.getWidth());
        assertEquals(256, out.getHeight());
    }

    @Test
    void smallPngIsNotEnlargedAndBecomesJpeg() throws IOException {
        String url = service.saveProfileImage(7L, file("me.png", "image/png", image("png", 100, 80)));

        BufferedImage out = ImageIO.read(saved(url).toFile());
        assertEquals(100, out.getWidth());
        assertEquals(80, out.getHeight());
    }

    @Test
    void contentIsCheckedNotTheFileNameOrDeclaredType() throws IOException {
        byte[] notAnImage = "just some text".getBytes();
        ApiException e = assertThrows(ApiException.class,
                () -> service.saveProfileImage(7L, file("me.jpg", "image/jpeg", notAnImage)));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());

        // a real GIF is a valid image but not an allowed type
        byte[] gif = image("gif", 10, 10);
        e = assertThrows(ApiException.class, () -> service.saveProfileImage(7L, file("me.png", "image/png", gif)));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void emptyFileIsRejected() {
        ApiException e = assertThrows(ApiException.class,
                () -> service.saveProfileImage(7L, file("me.jpg", "image/jpeg", new byte[0])));
        assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    }

    @Test
    void onlyOwnerCanDeleteTheirUploadedFile() throws IOException {
        String url = service.saveProfileImage(7L, file("me.jpg", "image/jpeg", image("jpg", 50, 50)));

        service.deleteIfOwnedBy(url, 8L);          // somebody else: ignored
        assertTrue(Files.exists(saved(url)));

        service.deleteIfOwnedBy("https://example.com/x.jpg", 7L);   // external link: ignored
        service.deleteIfOwnedBy(url, 7L);          // owner: deleted
        assertFalse(Files.exists(saved(url)));
    }

    @Test
    void referenceValidationAcceptsEmptyExternalAndOwnUploadsOnly() {
        assertDoesNotThrow(() -> service.validateReference(null));
        assertDoesNotThrow(() -> service.validateReference(""));
        assertDoesNotThrow(() -> service.validateReference("https://images.unsplash.com/photo-1"));
        assertDoesNotThrow(() -> service.validateReference("/uploads/profile-images/7-abc123.jpg"));

        assertThrows(ApiException.class, () -> service.validateReference("/uploads/profile-images/../../etc/passwd"));
        assertThrows(ApiException.class, () -> service.validateReference("javascript:alert(1)"));
        assertThrows(ApiException.class, () -> service.validateReference("/somewhere/else.jpg"));
    }
}