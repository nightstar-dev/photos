package com.josuesProjects.photos.service;

import com.josuesProjects.photos.model.Photo;
import com.josuesProjects.photos.repository.PhotoRepository;
import org.springframework.stereotype.Service;

@Service
public class PhotoService {
    private final PhotoRepository photoRepository;

    public PhotoService(PhotoRepository photoRepository) {
        this.photoRepository = photoRepository;
    }

    public Iterable<Photo> get() {
        return photoRepository.findAll();
    }

    public Photo get(Long id) {
        return photoRepository.findById(id).orElse(null);
    }

    public boolean remove(Long id) {
        if (!photoRepository.existsById(id)) {
            return false;
        }
        photoRepository.deleteById(id);
        return true;
    }

    public Photo save(String fileName, String contentType, byte[] data) {
        Photo photo = new Photo();
        photo.setContentType(contentType);
        photo.setFileName(fileName);
        photo.setData(data);
        return photoRepository.save(photo);
    }
}
