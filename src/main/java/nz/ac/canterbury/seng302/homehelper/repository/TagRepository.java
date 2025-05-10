package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepository {
    List<Tag> findAll();

    @Query("SELECT tag FROM Tag tag WHERE tag.name == :name")
    Tag findByName(String name);
}
