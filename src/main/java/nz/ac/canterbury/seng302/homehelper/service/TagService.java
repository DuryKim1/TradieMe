package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.List;


@Service
public class TagService {
    private final TagRepository tagRepository;
    private final ValidationService validationService;

    @Autowired
    public TagService(TagRepository tagRepository, ValidationService validationService) {
        this.tagRepository = tagRepository;
        this.validationService = validationService;
    }

    public void addTag(Tag tag) {
        tagRepository.save(tag);
    }

    public Tag getTagByName(String name) {
        return tagRepository.findByName(name);
    }


    public void setTagErrorMessages(Model model, String errorMessage) {
        if (errorMessage.contains("TAG-NUM")) {
            model.addAttribute("tagErrorMessage", "There is already five tags for this renovation record.");
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("TAG-EXISTS")) {
            model.addAttribute("tagErrorMessage", "There is already a tag with that name.");
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("LENGTH")) {
            model.addAttribute("tagErrorMessage", "The tags must be less than 15 characters long.");
            model.addAttribute("showAddTagField", true);

        } else if (errorMessage.contains("LETTER")) {
            model.addAttribute("tagErrorMessage", "The tag must contain at least one letter.");
            model.addAttribute("showAddTagField", true);

        }
    }
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

}
