package com.josuesProjects.photos.web;

import com.josuesProjects.photos.model.Photo;
import com.josuesProjects.photos.service.PhotoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;

@RestController
public class PhotoController {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final long MAX_PIXELS = 25_000_000L;
    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping("/")
    public String hello() {
        return "Photos API is running";
    }

    @GetMapping("/photos")
    public Iterable<Photo> get(@RequestAttribute("photoOwner") String owner) {
        return photoService.get(owner);
    }

    @GetMapping("/photos/{id}")
    public Photo get(@PathVariable Long id, @RequestAttribute("photoOwner") String owner) {
        Photo photo = photoService.get(id,owner);
        if (photo == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return photo;
    }

    @DeleteMapping("/photos/{id}")
    public void delete(@PathVariable Long id, @RequestAttribute("photoOwner") String owner) {
        if (!photoService.remove(id,owner)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/photos")
    public Photo create(@RequestPart("data") MultipartFile file, @RequestAttribute("photoOwner") String owner) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image is empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatusCode.valueOf(413), "Maximum image size is 5 MB");
        }

        byte[] data = file.getBytes();
        String type = detectImageType(data);
        String extension = MediaType.IMAGE_PNG_VALUE.equals(type) ? ".png" : ".jpg";
        return photoService.save(safeFileName(file.getOriginalFilename(), extension), type, data, owner);
    }

    private static String detectImageType(byte[] data) {
        // Match a supported image format from its bytes, not a client-supplied MIME type.
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            if (input == null) throw invalidImage();
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalidImage();

            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                String type = switch (format) {
                    case "png" -> MediaType.IMAGE_PNG_VALUE;
                    case "jpeg", "jpg" -> MediaType.IMAGE_JPEG_VALUE;
                    default -> throw invalidImage();
                };
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image dimensions");
                }
                return type;
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw invalidImage();
        }
    }

    private static ResponseStatusException invalidImage() {
        return new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only readable JPEG and PNG image headers are accepted");
    }

    private static String safeFileName(String original, String extension) {
        String name = original == null ? "photo" : original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1);
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        name = name.replaceAll("[^A-Za-z0-9_-]", "_");
        if (name.isBlank()) name = "photo";
        return name.substring(0, Math.min(name.length(), 100)) + extension;
    }
}
