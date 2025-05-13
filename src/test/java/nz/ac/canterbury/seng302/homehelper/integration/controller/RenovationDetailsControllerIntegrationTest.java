package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@SpringBootTest
public class RenovationDetailsControllerIntegrationTest {
    @MockBean
    private TagRepository tagRepository;

    @Autowired
    private RenovationDetailsController renovationDetailsController;

    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private TagService tagService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    private MockMvc mockMvc;

    @PostConstruct
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(renovationDetailsController).build(); }

    @Test
    void testAddingTags_WithValidValues() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord();
        renovationRecord.setUserEmail("test@test.com");
        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        mockMvc.perform(post("/my-renovations/details/add-tag")
                .param("id", "1")
                .param("newTag", "Chic")
                .param("task-page", "1")
                .principal(principal));
        ArgumentCaptor<Tag> tagArgumentCaptor = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.times(1)).save(tagArgumentCaptor.capture());
        Tag tag = tagArgumentCaptor.getValue();
        Assertions.assertEquals("chic", tag.getName());
    }

    @Test
    void removeTag_UserIsNotOwner_TagIsNotRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description");
        record.setUserEmail("test@test.com");
        Tag tag = new Tag("chic");

        record.addTag(tag);
        tag.addRenovationRecord(record);

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        Mockito.when(tagRepository.findByName("chic")).thenReturn(tag);

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("evil@evil.com");

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("chic").getRenovationRecords().isEmpty());

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Chic")
                .principal(principal));

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("chic").getRenovationRecords().isEmpty());
    }

    @Test
    void removeTag_UserIsOwnerAndTagExists_TagIsRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description");
        record.setUserEmail("test@test.com");
        Tag tag = new Tag("chic");

        record.addTag(tag);
        tag.addRenovationRecord(record);

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        Mockito.when(tagRepository.findByName("chic")).thenReturn(tag);

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("chic").getRenovationRecords().isEmpty());

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Chic")
                .principal(principal));

        Assertions.assertTrue(renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(tagService.getTagByName("chic").getRenovationRecords().isEmpty());
    }

    @Test
    void removeTag_UserIsOwnerAndTagNotExists_NoTagsAreRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description");
        record.setUserEmail("test@test.com");

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");

        int renoSize = renovationRecordService.getRecordById(1).getTags().size();

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Chic")
                .principal(principal));

        Assertions.assertTrue(renovationRecordService.getRecordById(1).getTags().size() == renoSize);
    }
}
