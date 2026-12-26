package com.josuesProjects.photos.web;

import com.josuesProjects.photos.model.Photo;
import com.josuesProjects.photos.service.PhotoService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DownloadController {
    private final PhotoService photoService;

    public DownloadController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @RequestAttribute("photoOwner") String owner) {
        Photo photo = photoService.get(id,owner);
        if (photo == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        MediaType type = switch (photo.getContentType() == null ? "" : photo.getContentType()) {
            case MediaType.IMAGE_PNG_VALUE -> MediaType.IMAGE_PNG;
            case MediaType.IMAGE_JPEG_VALUE -> MediaType.IMAGE_JPEG;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
        String fileName = photo.getFileName();
        if (fileName == null || !fileName.matches("[A-Za-z0-9_-]{1,100}\\.(png|jpg)")) {
            fileName = "photo-" + id + ".bin";
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        headers.setContentDisposition(ContentDisposition.attachment().filename(fileName).build());
        headers.set("X-Content-Type-Options", "nosniff");
        headers.setCacheControl("no-store");
        return new ResponseEntity<>(photo.getData(), headers, HttpStatus.OK);
    }
}
