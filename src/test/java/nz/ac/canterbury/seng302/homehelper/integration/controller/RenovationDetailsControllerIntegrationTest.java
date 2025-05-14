package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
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
import java.util.List;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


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
    public void getRenovationDetails_RenovationRecordIsPrivateAndUserIsTheOwner_ReturnsRenovationDetailsTemplate() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", false));
    }

    @Test
    public void getRenovationDetails_RenovationRecordIsPrivateAndUserIsNotTheOwner_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("jane@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    public void getRenovationDetails_RenovationRecordIsPublicAndUserIsNotTheOwner_ReturnsRenovationDetailsTemplate() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("jane@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"));
    }

    @Test
    public void getRenovationDetails_InvalidPageNumber_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        renovationRecord.setTasks(List.of(new Task("Task", "Task", "")));
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("task-page", "0")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    void testAddingTags_WithValidValues() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord();
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        mockMvc.perform(post("/my-renovations/details/add-tag")
                .param("id", "1")
                .param("newTag", "Chic")
                .param("task-page", "1"));
        ArgumentCaptor<Tag> tagArgumentCaptor = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.times(1)).save(tagArgumentCaptor.capture());
        Tag tag = tagArgumentCaptor.getValue();
        Assertions.assertEquals("chic", tag.getName());
    }

}
