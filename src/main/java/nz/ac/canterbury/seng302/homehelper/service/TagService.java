package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

/**
 * Service class for tags
 * This class links automatically with @link{TagRepository}
 */
@Service
public class TagService {
    private final TagRepository tagRepository;
    private final ValidationService validationService;
    private final ModerationService moderationService;

    public static final String TAG_NAME_TOO_LONG = "The tags must be less than 15 characters long";
    public static final String TAG_NAME_NO_LETTERS = "The tag must contain at least one letter";
    public static final String TAG_NAME_INVALID_CHARS = "The tag must not contain any & or ; characters";
    public static final String TAG_ALREADY_EXISTS = "There is already a tag with that name";
    public static final String FIVE_TAGS_ALREADY_EXIST = "You cannot add more than 5 tags";
    public static final String TAG_NAME_CONTAINS_PROFANITY = "Tag is not following the system language standards";

    @Autowired
    public TagService(TagRepository tagRepository, ValidationService validationService, ModerationService moderationService) {
        this.tagRepository = tagRepository;
        this.validationService = validationService;
        this.moderationService = moderationService;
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

    public String validateTag(RenovationRecord record, String tagName) throws IOException {
        String error = "";

        if (!validationService.tagNameContainsLetters(tagName)) {
            error = TAG_NAME_NO_LETTERS;
        } else if (!validationService.correctTagNameLength(tagName)) {
            error = TAG_NAME_TOO_LONG;
        } else if (validationService.tagNameContainsInvalidCharacters(tagName)) {
            error = TAG_NAME_INVALID_CHARS;
        } else if (!validationService.checkTagsLessThanFive(record)) {
            error = FIVE_TAGS_ALREADY_EXIST;
        } else if (validationService.checkRenovationContainsTag(record, tagName)) {
            error = TAG_ALREADY_EXISTS;
        } else if (moderationService.isProfanity(tagName)) {
            error = TAG_NAME_CONTAINS_PROFANITY;
        }

        return error;
    }
    /**
     * Sets the error message for an invalid tag names
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param errorMessage the error message being assigned to the tag error message attribute
     */
    public void setTagErrorMessages(RedirectAttributes model, String errorMessage) {
        if (errorMessage.contains("TAG-NUM")) {
            model.addFlashAttribute("tagErrorMessage", "There is already five tags for this renovation record.");
        } else if (errorMessage.contains("TAG-EXISTS")) {
            model.addFlashAttribute("tagErrorMessage", "There is already a tag with that name.");
        } else if (errorMessage.contains("LENGTH")) {
            model.addFlashAttribute("tagErrorMessage", "The tags must be less than 15 characters long.");
        } else if (errorMessage.contains("LETTER")) {
            model.addFlashAttribute("tagErrorMessage", "The tag must contain at least one letter.");
        } else if (errorMessage.contains("BAD-CHARACTERS")) {
            model.addFlashAttribute("tagErrorMessage", "The tag must not contain any & or ; characters.");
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
