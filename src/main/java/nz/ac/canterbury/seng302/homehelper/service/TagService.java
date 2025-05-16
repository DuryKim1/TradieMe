package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for tags
 * This class links automatically with @link{TagRepository}
 */
@Service
public class TagService {
    private final TagRepository tagRepository;
    private final ValidationService validationService;
    private List<String> searchTags = new ArrayList<>();

    @Autowired
    public TagService(TagRepository tagRepository, ValidationService validationService) {
        this.tagRepository = tagRepository;
        this.validationService = validationService;
    }

    /**
     * Stores a new tag entity
     * @param tag tag being stored
     */
    public void addTag(Tag tag) {
        tagRepository.save(tag);
    }

    /**
     * Gets all tags from database storage that match a name
     * @param name name to find tags by
     * @return list of tags with
     */
    public Tag getTagByName(String name) {
        return tagRepository.findByName(name);
    }

    /**
     * Gets all tags in storage
     * @return list of all tags in storage
     */
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    /**
     * Gets all tag names that are in the search bar of the search page
     * @return all tag names in the search bar
     */
    public List<String> getSearchTags() {
        return searchTags;
    }

    /**
     * Adds a new tag name to the list of search tags in the search bar of the search page
     * @param tagName new tag name being added
     */
    public void addSearchTag(String tagName) {
        searchTags.add(tagName);
    }
}
