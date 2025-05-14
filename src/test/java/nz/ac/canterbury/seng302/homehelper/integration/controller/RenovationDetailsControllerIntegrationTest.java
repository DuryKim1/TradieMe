package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class RenovationDetailsControllerIntegrationTest {
    @Autowired
    private RenovationDetailsController renovationDetailsController;

    @MockBean
    private TagRepository tagRepository;

    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private TagService tagService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private UserService userService;

    private MockMvc mockMvc;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationDetailsController).build();
    }

    @Test
    public void getRenovationDetails_RenovationRecordIsPrivateAndUserIsTheOwner_ReturnsRenovationDetailsTemplate() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");
        User user = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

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
        User user = new User("Jane", "Doe", "jane@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", true));
    }

    @Test
    public void getRenovationDetails_InvalidPageNumberForNonPaginatedTasks_ReturnsErrorPage() throws Exception {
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
                        .param("task-page", "1000")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    public void getRenovationDetails_InvalidPageNumberForPaginatedTasks_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tasks.add(new Task("Task", "Task", ""));
        }
        renovationRecord.setTasks(tasks);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("task-page", "1000")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    public void testAddingTags_WithValidValues() throws Exception {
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
        Tag tag = renovationRecord.getTags().get(0);
        Assertions.assertEquals("chic", tag.getName());
    }

    @Test
    void removeTag_UserIsNotOwner_TagIsNotRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description", List.of(), "test@test.com");
        Tag tag = new Tag("choc");

        record.addTag(tag);
        tag.addRenovationRecord(record);

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        Mockito.when(tagRepository.findByName("choc")).thenReturn(tag);

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("evil@evil.com");

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("choc").getRenovationRecords().isEmpty());

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Choc")
                .principal(principal));

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("choc").getRenovationRecords().isEmpty());
    }

    @Test
    void removeTag_UserIsOwnerAndTagExists_TagIsRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description", List.of(), "test@test.com");
        Tag tag = new Tag("choc");

        record.addTag(tag);
        tag.addRenovationRecord(record);

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        Mockito.when(tagRepository.findByName("choc")).thenReturn(tag);

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");

        Assertions.assertTrue(!renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(!tagService.getTagByName("choc").getRenovationRecords().isEmpty());

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Choc")
                .principal(principal));

        Assertions.assertTrue(renovationRecordService.getRecordById(1).getTags().isEmpty());
        Assertions.assertTrue(tagService.getTagByName("choc").getRenovationRecords().isEmpty());
    }

    @Test
    void removeTag_UserIsOwnerAndTagNotExists_NoTagsAreRemoved() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description", List.of(), "test@test.com");

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(record));

        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");

        int renoSize = renovationRecordService.getRecordById(1).getTags().size();

        mockMvc.perform(post("/my-renovations/details/remove-tag")
                .param("id", "1")
                .param("tagNameRemove", "Choc")
                .principal(principal));

        Assertions.assertTrue(renovationRecordService.getRecordById(1).getTags().size() == renoSize);
    }
    @Test
    public void updatePublicStatus_InvalidRenovationRecordID_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(false);

        mockMvc.perform(post("/my-renovations/details/update-public-status")
                        .param("id", "2")
                        .param("public", "true")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    public void updatePublicStatus_PublicParameterSetToTrue_RenovationRecordSetToPublic() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(false);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(post("/my-renovations/details/update-public-status")
                        .param("id", "1")
                        .param("public", "true")
                        .principal(mockPrincipal))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<RenovationRecord> recordCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(recordCaptor.capture());
        RenovationRecord record = recordCaptor.getValue();
        Assertions.assertTrue(record.getIsPublic());
    }
}
