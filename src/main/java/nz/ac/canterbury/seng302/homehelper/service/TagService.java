package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service class for tags
 */
@Service
public class TagService {
    private final TagRepository tagRepository;
    private final ValidationService validationService;

    public static final String TAG_NAME_TOO_LONG = "The tags must be less than 15 characters long";
    public static final String TAG_NAME_NO_LETTERS = "The tag must contain at least one letter";
    public static final String TAG_NAME_INVALID_CHARS = "The tag must not contain any & or ; characters";
    public static final String TAG_ALREADY_EXISTS = "There is already a tag with that name";
    public static final String FIVE_TAGS_ALREADY_EXIST = "You cannot add more than 5 tags";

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
     * Validates a new search tag being added to the string of current search tags
     * If valid, new tag gets added, otherwise an exception is thrown
     * @param currentSearchTags String of search tags currently in the search bar
     * @param newSearchTag New tag wanting to be added
     * @return Current search tags with new tag concatenated
     */
    public String addNewSearchTag(String currentSearchTags, String newSearchTag) {
        if (currentSearchTags == null || currentSearchTags.isEmpty()) {
            currentSearchTags = newSearchTag;
        } else {
            List<String> tagList = List.of(currentSearchTags.split(";"));
            if (tagList.contains(newSearchTag)) {
                throw new IllegalArgumentException(TAG_ALREADY_EXISTS);
            } else if (tagList.size() == 5) {
                throw new IllegalArgumentException(FIVE_TAGS_ALREADY_EXIST);
            } else {
                currentSearchTags = currentSearchTags.concat(";" + newSearchTag);
            }
        }
        return currentSearchTags;
    }

    /**
     * Sets the error message for an invalid tag names
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param errorMessage the error message being assigned to the tag error message attribute
     */
    public void setTagErrorMessages(Model model, String errorMessage) {
        if (errorMessage.contains("TAG-NUM")) {
            model.addAttribute("tagErrorMessage", FIVE_TAGS_ALREADY_EXIST);
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("TAG-EXISTS")) {
            model.addAttribute("tagErrorMessage", TAG_ALREADY_EXISTS);
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("LENGTH")) {
            model.addAttribute("tagErrorMessage", TAG_NAME_TOO_LONG);
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("LETTER")) {
            model.addAttribute("tagErrorMessage", TAG_NAME_NO_LETTERS);
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("BAD-CHARACTERS")) {
            model.addAttribute("tagErrorMessage", TAG_NAME_INVALID_CHARS);
            model.addAttribute("showAddTagField", true);
        }
    }

    /**
     * Deletes a tag from the repository
     * @param tag A tag object which is no longer linked to any records
     */
    public void deleteTag(Tag tag) {
        tagRepository.delete(tag);
    }
}
