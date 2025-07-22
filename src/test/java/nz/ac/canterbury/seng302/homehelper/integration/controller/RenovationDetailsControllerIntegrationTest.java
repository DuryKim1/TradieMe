package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.ModerationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.*;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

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
    private JobRepository jobRepository;

    @MockBean
    private UserRepository userRepository;

    @Autowired
    private TagService tagService;

    @MockBean
    private ModerationService moderationService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    private MockMvc mockMvc;
    private Principal principal;
    private RenovationRecord renovationRecord;
    private User user;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationDetailsController).build();
        renovationRecord = new RenovationRecord("John", "Cena", null, "john@cena.com");
        user = new User("John", "Cena", "john@cena.com", "PASSWORD", null, null);
        principal = Mockito.mock(Principal.class);
    }

    @Test
    void testAddingTag_WithValidValues_TagAdded() throws Exception {

        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(moderationService.isProfanity(Mockito.anyString())).thenReturn(false);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "Chic")
                        .param("job-page", "1")
                        .principal(principal))
                .andExpect(model().attributeDoesNotExist("tagErrorMessage"));
        ArgumentCaptor<Tag> tagArgumentCaptor = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.times(1)).save(tagArgumentCaptor.capture());
        Tag tag = tagArgumentCaptor.getValue();
        Assertions.assertEquals("chic", tag.getName());
    }

    @Test
    public void getRenovationDetails_RenovationRecordIsPrivateAndUserIsTheOwner_ReturnsRenovationDetailsTemplate() throws Exception {
        Mockito.when(principal.getName()).thenReturn("john@example.com");
        User user = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

        RenovationRecord renovationRecord1 = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord1.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord1), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));


        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1")
                        .principal(principal))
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
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));


        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", true));
    }

    @Test
    public void getRenovationDetails_InvalidPageNumberForNonPaginatedJobs_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        renovationRecord.setJobs(List.of(new Job("Job", "Job", "", "")));
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1000")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    public void getRenovationDetails_InvalidPageNumberForPaginatedJobs_ReturnsErrorPage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord renovationRecord = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setIsPublic(true);
        List<Job> jobs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            jobs.add(new Job("Job", "Job", "", ""));
        }
        renovationRecord.setJobs(jobs);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));

        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1000")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    void testAddingTags_WithValidValues() throws Exception {

        RenovationRecord renovationRecord = new RenovationRecord();
        renovationRecord.setUserEmail("test@test.com");
        Principal principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("test@test.com");
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(moderationService.isProfanity("Chic")).thenReturn(false);
        mockMvc.perform(post("/my-renovations/details/add-tag")
                .param("id", "1")
                .param("newTag", "Chic")
                .param("job-page", "1")
                .principal(principal));
        Tag tag = renovationRecord.getTags().get(0);
        Assertions.assertEquals("chic", tag.getName());
    }

    static Stream<Arguments> invalidTags() {
        return Stream.of(
                Arguments.of("Tag;Tag"),
                Arguments.of("Tag&Tag")
        );
    }
    @ParameterizedTest
    @MethodSource("invalidTags")
    void testAddingTag_RecordNoTagsTagContainsInvalidCharacters_ThrowsError(String invalidTag) throws Exception {
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", invalidTag)
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.TAG_NAME_INVALID_CHARS));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    void testAddingTag_RecordNoTagsTagNameLengthGreaterThan15_ThrowsError() throws Exception {
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "TagTagTagTagTagT")
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.TAG_NAME_TOO_LONG));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    void testAddingTag_RecordNoTagsTagNameNoLetters_ThrowsError() throws Exception {
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);
        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "12345")
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.TAG_NAME_NO_LETTERS));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    void testAddingTag_RecordFiveTagsTagNameValid_ThrowsError() throws Exception {
        renovationRecord.addTag(new Tag("a"));
        renovationRecord.addTag(new Tag("b"));
        renovationRecord.addTag(new Tag("c"));
        renovationRecord.addTag(new Tag("d"));
        renovationRecord.addTag(new Tag("e"));
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "tag")
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.FIVE_TAGS_ALREADY_EXIST));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    void testAddingTag_RecordOneTagsTagAlreadyExists_ThrowsError() throws Exception {
        renovationRecord.addTag(new Tag("a"));
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "a")
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.TAG_ALREADY_EXISTS));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    void testAddingTag_RecordNoTagsTagContainsProfanity_ThrowsError() throws Exception {
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord));
        Mockito.when(principal.getName()).thenReturn("john@cena.com");
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord), any(Pageable.class))).thenReturn(new SliceImpl<>(Collections.emptyList()));
        Mockito.when(userRepository.findByEmailContainingIgnoreCase("john@cena.com")).thenReturn(user);
        Mockito.when(moderationService.isProfanity("fuck")).thenReturn(Boolean.TRUE);

        mockMvc.perform(post("/my-renovations/details/add-tag")
                        .param("id", "1")
                        .param("newTag", "fuck")
                        .param("job-page", "1")
                        .param("search", "false-0--")
                        .principal(principal))
                .andExpect(flash().attribute("tagErrorMessage", TagService.TAG_NAME_CONTAINS_PROFANITY));

        ArgumentCaptor<Tag> argument = ArgumentCaptor.forClass(Tag.class);
        Mockito.verify(tagRepository, Mockito.never()).save(argument.capture());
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
    void removeTag_UserIsOwnerAndTagNoLongerExists_TagIsRemovedFromDatabase() throws Exception {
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
        Mockito.verify(tagRepository, Mockito.times(1)).delete(Mockito.any());
    }

    @Test
    void removeTag_UserIsOwnerAndTagExists_TagIsNotRemovedFromDatabase() throws Exception {
        RenovationRecord record = new RenovationRecord("name", "description", List.of(), "test@test.com");
        RenovationRecord record2 = new RenovationRecord("Example", "description", List.of(), "test@test.com");
        Tag tag = new Tag("choc");

        record.addTag(tag);
        tag.addRenovationRecord(record);
        tag.addRenovationRecord(record2);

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
        Assertions.assertEquals(tagService.getTagByName("choc").getRenovationRecords(), List.of(record2));
        Mockito.verify(tagRepository, Mockito.times(0)).delete(Mockito.any());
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

    static Stream<Arguments> jobStatuses() {
        return Stream.of(
                Arguments.of("Not Started"),
                Arguments.of("In Progress"),
                Arguments.of("Completed"),
                Arguments.of("Cancelled"),
                Arguments.of("Blocked")
        );
    }
    @ParameterizedTest
    @MethodSource("jobStatuses")
    public void updateJobStatus_NewStatusSet_JobStatusChangedToNewStatus(String jobStatus) throws Exception {
        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), "john@example.com");
        record.setId(1L);
        Job job = new Job("Job", "Job", "No Category", null);
        job.setId(1L);
        job.setRenovationRecord(record);
        record.setJobs(List.of(job));
        Mockito.when(jobRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(job));

        mockMvc.perform(post("/my-renovations/details/update-job-status")
                        .param("jobId", "1")
                        .param("newJobStatus", jobStatus))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        Mockito.verify(jobRepository).save(jobCaptor.capture());
        job = jobCaptor.getValue();
        Assertions.assertEquals(jobStatus, job.getStatus());
    }

    @Test
    public void getRenovationDetails_FilteredJobs_NoFilter() throws Exception {
        Mockito.when(principal.getName()).thenReturn("john@example.com");
        User user = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

        RenovationRecord renovationRecord1 = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        Job job1 = new Job("job1", "job1", "28/02/2077", "28/03/2077");
        job1.setStatus("Not Started");
        renovationRecord1.setJobs(List.of(job1));
        renovationRecord1.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        Mockito.when(jobRepository.findAllFromRenovationRecord(eq(renovationRecord1), any(Pageable.class))).thenReturn(new SliceImpl<>(List.of(job1)));


        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1")
                        .param("filter", "false")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", false))
                .andExpect(model().attribute("jobs", List.of(job1)))
                .andExpect(model().attribute("jobPages", Collections.singletonList(1)));
    }

    @Test
    public void getRenovationDetails_FilteredJobs_FilteredWithResult() throws Exception {
        Mockito.when(principal.getName()).thenReturn("john@example.com");
        User user = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

        RenovationRecord renovationRecord1 = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        Job job1 = new Job("job1", "job1", "28/02/2077", "28/03/2077");
        job1.setStatus("Not Started");
        Job job2 = new Job("job2", "job2", "28/02/2077", "28/03/2077");
        job1.setStatus("In Progress");
        renovationRecord1.setJobs(List.of(job1, job2));
        renovationRecord1.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        Mockito.when(jobRepository.findAllFromRenovationRecordFiltered(eq(renovationRecord1), any(Pageable.class), eq("Not Started"))).thenReturn(new SliceImpl<>(List.of(job1)));


        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1")
                        .param("filter", "Not Started")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", false))
                .andExpect(model().attribute("jobs", List.of(job1)))
                .andExpect(model().attribute("jobPages", Collections.singletonList(1)));
    }

    @Test
    public void getRenovationDetails_FilteredJobs_NoResults() throws Exception {
        Mockito.when(principal.getName()).thenReturn("john@example.com");
        User user = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        Mockito.when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);

        RenovationRecord renovationRecord1 = new RenovationRecord("Record", "Record", List.of(), "john@example.com");
        Job job1 = new Job("job1", "job1", "28/02/2077", "28/03/2077");
        job1.setStatus("Not Started");
        renovationRecord1.setId(1L);
        Mockito.when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        Mockito.when(jobRepository.findAllFromRenovationRecordFiltered(eq(renovationRecord1), any(Pageable.class), eq("Blocked"))).thenReturn(new SliceImpl<>(Collections.emptyList()));


        mockMvc.perform(get("/my-renovations/details")
                        .param("name", "Record")
                        .param("id", "1")
                        .param("job-page", "1")
                        .param("filter", "Blocked")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationDetailsTemplate"))
                .andExpect(model().attribute("publicUser", false))
                .andExpect(model().attribute("jobs", Collections.emptyList()))
                .andExpect(model().attribute("jobPages", Collections.emptyList()));
    }
}
