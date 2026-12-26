package com.josuesProjects.photos.service;
import com.josuesProjects.photos.model.Photo;
import com.josuesProjects.photos.repository.PhotoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PhotoService {
    private final PhotoRepository repository;
    public PhotoService(PhotoRepository repository){this.repository=repository;}
    @Transactional(readOnly=true)
    public Iterable<Photo> get(String owner){return repository.recentByOwner(owner);}
    @Transactional(readOnly=true)
    public Photo get(Long id,String owner){return repository.findByIdAndOwnerName(id,owner).orElse(null);}
    public boolean remove(Long id,String owner){
        Photo photo=get(id,owner);
        if(photo==null)return false;
        repository.delete(photo);return true;
    }
    public Photo save(String fileName,String contentType,byte[] data,String owner){
        Photo photo=new Photo();
        photo.setFileName(fileName);photo.setContentType(contentType);photo.setData(data);photo.setOwnerName(owner);
        return repository.save(photo);
    }
}
