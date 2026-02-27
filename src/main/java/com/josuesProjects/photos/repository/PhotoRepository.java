package com.josuesProjects.photos.repository;

import com.josuesProjects.photos.model.Photo;
import org.springframework.data.repository.CrudRepository;

public interface PhotoRepository extends CrudRepository<Photo, Integer> {

}
