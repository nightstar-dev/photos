package com.josuesProjects.photos.repository;

import com.josuesProjects.photos.model.Photo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PhotoRepository extends CrudRepository<Photo,Long> {
    @Query("SELECT ID, FILE_NAME, CONTENT_TYPE, OWNER_NAME FROM PHOTOS WHERE OWNER_NAME = :owner ORDER BY ID DESC LIMIT 50")
    List<Photo> recentByOwner(@Param("owner") String owner);
    Optional<Photo> findByIdAndOwnerName(Long id, String ownerName);
}
