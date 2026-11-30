package za.ac.cput.uniworksbackend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import za.ac.cput.uniworksbackend.exception.ApiException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stores uploaded profile photos on disk.
 * Every upload is decoded, shrunk to at most 512px and re-saved as a JPEG. That keeps the Talent page fast
 * and removes hidden data such as the GPS location phones put in photos.
 */
@Service
public class ProfilePhotoService {

    private static final Logger log = LoggerFactory.getLogger(ProfilePhotoService.class);

    /** Public URL prefix; WebConfig serves the upload folder under /uploads/**. */
    public static final String URL_PREFIX = "/uploads/profile-images/";

    /** Our own file names look like 12-3f9a....jpg (owner id, dash, random id). */
    private static final Pattern LOCAL_URL = Pattern.compile("^" + URL_PREFIX + "(\\d+)-([A-Za-z0-9]+\\.jpg)$");
    private static final Pattern EXTERNAL_URL = Pattern.compile("^https?://\\S+$");

    private static final int MAX_SIDE = 512;
    private static final long MAX_PIXELS = 40_000_000L;

    private final Path dir;

    public ProfilePhotoService(@Value("${uniworks.upload.dir:uploads}") String uploadDir) {
        this.dir = Paths.get(uploadDir, "profile-images").toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create upload folder " + dir, e);
        }
    }

    private record ImageInfo(String format, int width, int height) {
    }

    /** Validates, resizes and saves the photo; returns the URL path to store on the profile. */
    public String saveProfileImage(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Choose a photo to upload");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badRequest("Could not read the uploaded file");
        }
        ImageInfo info = inspect(bytes);

        String name = userId + "-" + UUID.randomUUID().toString().replace("-", "") + ".jpg";
        Path target = dir.resolve(name);
        try {
            BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(bytes));
            if (decoded == null) {
                throw ApiException.badRequest("Could not read that image");
            }
            if ("jpeg".equals(info.format())) {
                decoded = applyOrientation(decoded, readJpegOrientation(bytes));   // phone photos
            }
            writeJpeg(scaleDown(decoded, MAX_SIDE), target);
        } catch (ApiException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            log.warn("Could not process uploaded image: {}", e.toString());
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // nothing more we can do
            }
            throw ApiException.badRequest("Could not read that image - try another JPEG or PNG");
        }
        return URL_PREFIX + name;
    }

    /**
     * A profile image must be empty (remove it), a normal http(s) link (older demo data) or one of our own
     * uploaded files. Anything else is rejected.
     */
    public void validateReference(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!EXTERNAL_URL.matcher(value).matches() && !LOCAL_URL.matcher(value).matches()) {
            throw ApiException.badRequest("profileImage must be an uploaded photo or an http(s) link");
        }
    }

    /** Deletes an uploaded file when it belongs to this user; ignores external links and other people's files. */
    public void deleteIfOwnedBy(String url, Long userId) {
        if (url == null || userId == null) {
            return;
        }
        Matcher m = LOCAL_URL.matcher(url);
        if (!m.matches() || !m.group(1).equals(userId.toString())) {
            return;
        }
        try {
            Files.deleteIfExists(dir.resolve(userId + "-" + m.group(2)));
        } catch (IOException e) {
            log.warn("Could not delete old photo {}: {}", url, e.toString());
        }
    }

    /** Reads the real format from the file contents (not the file name or the browser's claim). */
    private ImageInfo inspect(byte[] bytes) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
            if (readers == null || !readers.hasNext()) {
                throw ApiException.badRequest("Only JPEG and PNG photos are allowed");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in);
                String format = reader.getFormatName().toLowerCase();
                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw ApiException.badRequest("Only JPEG and PNG photos are allowed");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if ((long) width * height > MAX_PIXELS) {
                    throw ApiException.badRequest("That image has too many pixels - choose a smaller photo");
                }
                return new ImageInfo(format, width, height);
            } finally {
                reader.dispose();
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof ApiException api) {
                throw api;
            }
            throw ApiException.badRequest("Could not read that image - try another JPEG or PNG");
        }
    }

    // ------------------------------------------------------------------ image helpers (JDK only)

    /** Shrinks so the longer side is at most maxSide (never enlarges). Halves in steps for a smoother result. */
    private static BufferedImage scaleDown(BufferedImage src, int maxSide) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (Math.max(w, h) <= maxSide) {
            return draw(src, w, h);   // still converts to plain RGB (white behind any transparency)
        }
        double ratio = (double) maxSide / Math.max(w, h);
        int targetW = Math.max(1, (int) Math.round(w * ratio));
        int targetH = Math.max(1, (int) Math.round(h * ratio));
        BufferedImage current = src;
        int cw = w;
        int ch = h;
        while (cw / 2 >= targetW && ch / 2 >= targetH) {
            cw /= 2;
            ch /= 2;
            current = draw(current, cw, ch);
        }
        return draw(current, targetW, targetH);
    }

    /** Draws onto a new RGB image: JPEG has no transparency, so transparent PNG areas become white, not black. */
    private static BufferedImage draw(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(src, 0, 0, w, h, Color.WHITE, null);
        } finally {
            g.dispose();
        }
        return out;
    }

    private static void writeJpeg(BufferedImage img, Path target) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        try (ImageOutputStream out = ImageIO.createImageOutputStream(target.toFile())) {
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(0.85f);
            writer.setOutput(out);
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
    }

    /** Reads the EXIF "orientation" flag (1-8) that phones store instead of rotating the pixels; 1 = upright. */
    private static int readJpegOrientation(byte[] b) {
        try {
            if (b.length < 4 || (b[0] & 0xFF) != 0xFF || (b[1] & 0xFF) != 0xD8) {
                return 1;
            }
            int pos = 2;
            while (pos + 4 <= b.length) {
                if ((b[pos] & 0xFF) != 0xFF) {
                    return 1;
                }
                int marker = b[pos + 1] & 0xFF;
                if (marker == 0xDA || marker == 0xD9) {
                    return 1;   // image data starts: no EXIF block was found
                }
                int len = ((b[pos + 2] & 0xFF) << 8) | (b[pos + 3] & 0xFF);
                if (len < 2) {
                    return 1;
                }
                if (marker == 0xE1 && pos + 10 <= b.length
                        && b[pos + 4] == 'E' && b[pos + 5] == 'x' && b[pos + 6] == 'i'
                        && b[pos + 7] == 'f' && b[pos + 8] == 0) {
                    return orientationFromTiff(b, pos + 10, Math.min(b.length, pos + 2 + len));
                }
                pos += 2 + len;
            }
        } catch (RuntimeException ignored) {
            // damaged metadata: treat the photo as upright
        }
        return 1;
    }

    private static int orientationFromTiff(byte[] b, int start, int end) {
        if (start + 8 > end) {
            return 1;
        }
        boolean little = b[start] == 'I' && b[start + 1] == 'I';
        boolean big = b[start] == 'M' && b[start + 1] == 'M';
        if (!little && !big) {
            return 1;
        }
        long offset = u32(b, start + 4, little);
        int ifd = (int) (start + offset);
        if (offset > end || ifd + 2 > end) {
            return 1;
        }
        int count = u16(b, ifd, little);
        for (int i = 0; i < count; i++) {
            int entry = ifd + 2 + i * 12;
            if (entry + 12 > end) {
                return 1;
            }
            if (u16(b, entry, little) == 0x0112) {
                int v = u16(b, entry + 8, little);
                return v >= 1 && v <= 8 ? v : 1;
            }
        }
        return 1;
    }

    private static int u16(byte[] b, int o, boolean little) {
        return little ? (b[o] & 0xFF) | ((b[o + 1] & 0xFF) << 8)
                : ((b[o] & 0xFF) << 8) | (b[o + 1] & 0xFF);
    }

    private static long u32(byte[] b, int o, boolean little) {
        long lo = u16(b, little ? o : o + 2, little);
        long hi = u16(b, little ? o + 2 : o, little);
        return (hi << 16) | lo;
    }

    /** Turns the pixels upright according to the EXIF orientation value. */
    private static BufferedImage applyOrientation(BufferedImage src, int orientation) {
        if (orientation <= 1 || orientation > 8) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        AffineTransform t = new AffineTransform();
        switch (orientation) {
            case 2 -> { t.scale(-1.0, 1.0); t.translate(-w, 0); }
            case 3 -> { t.translate(w, h); t.rotate(Math.PI); }
            case 4 -> { t.scale(1.0, -1.0); t.translate(0, -h); }
            case 5 -> { t.rotate(-Math.PI / 2); t.scale(-1.0, 1.0); }
            case 6 -> { t.translate(h, 0); t.rotate(Math.PI / 2); }
            case 7 -> { t.scale(-1.0, 1.0); t.translate(-h, 0); t.translate(0, w); t.rotate(3 * Math.PI / 2); }
            default -> { t.translate(0, w); t.rotate(3 * Math.PI / 2); }   // 8
        }
        boolean swapped = orientation >= 5;
        BufferedImage out = new BufferedImage(swapped ? h : w, swapped ? w : h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, t, null);
        } finally {
            g.dispose();
        }
        return out;
    }
}
