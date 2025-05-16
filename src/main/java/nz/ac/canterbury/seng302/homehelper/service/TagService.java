package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

}
