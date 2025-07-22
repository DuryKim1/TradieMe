package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class UpdateJobIconControllerTest {

    private RenovationDetailsController renovationDetailsController;
    private JobService jobService;
    private RenovationRecordService renovationRecordService;
    private ValidationService validationService;
    private RenovationRecordRepository renovationRecordRepository;
    private JobRepository jobRepository;
    private MockMvc mockMvc;
    private LocationService locationService;
    private ModerationService moderationService;
    @Autowired
    private TagService tagService;
    @Autowired
    private TagRepository tagRepository;
    private static ExpenseService expenseService;

    @PostConstruct
    public void setup() {
        jobRepository = Mockito.mock(JobRepository.class);
        tagRepository = Mockito.mock(TagRepository.class);
        renovationRecordRepository = Mockito.mock(RenovationRecordRepository.class);
        renovationRecordService = new RenovationRecordService(renovationRecordRepository, Mockito.mock(RoomRepository.class), locationService);
        validationService = new ValidationService();
        moderationService = new ModerationService();
        jobService = new JobService(jobRepository, Mockito.mock(RoomRepository.class), validationService);
        expenseService = Mockito.mock(ExpenseService.class);
        tagService = new TagService(tagRepository, validationService, moderationService);
        moderationService = Mockito.mock(ModerationService.class);
        renovationDetailsController = new RenovationDetailsController(renovationRecordService, Mockito.mock(UserService.class), jobService, tagService, expenseService);
        mockMvc = MockMvcBuilders.standaloneSetup(renovationDetailsController).build();
    }


    @Test
    void updateJobIcon_IncorrectRenovationRecord_TakenToErrorPage() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);
        renovationRecord1.setJobs(new ArrayList<>());

        RenovationRecord renovationRecord2 = new RenovationRecord(
                "reno2","desc2", new ArrayList<>(), "jane@example.com" );
        renovationRecord2.setId(2L);

        Job job = new Job();
        job.setId(1L);
        job.setRenovationRecord(renovationRecord2);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(renovationRecordRepository.findById(2L)).thenReturn(Optional.of(renovationRecord2));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                        .param("id", renovationRecord1.getId().toString())
                        .param("jobId", job.getId().toString())
                        .param("selectedIcon", "")
                        .principal(principal))
                .andExpect(view().name("error"));
    }

    @Test
    void updateJobIcon_IsValid_Redirected() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);

        Job job = new Job();
        job.setId(1L);
        job.setRenovationRecord(renovationRecord1);
        renovationRecord1.setJobs(List.of(job));

        jobService.addJob(job);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                        .param("id", String.valueOf(renovationRecord1.getId().intValue()))
                        .param("jobId", String.valueOf(job.getId().intValue()))
                        .param("selectedIcon", "")
                        .principal(principal));
        verify(jobRepository, times(2)).save(any());
    }

    @Test
    void updateJobIcon_IsNotAValidIcon_IconNotUpdated() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);

        Job job = new Job();
        job.setId(1L);
        job.setRenovationRecord(renovationRecord1);
        renovationRecord1.setJobs(List.of(job));

        jobService.addJob(job);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                .param("id", String.valueOf(renovationRecord1.getId().intValue()))
                .param("jobId", String.valueOf(job.getId().intValue()))
                .param("selectedIcon", "not an icon") // input not an icon
                .principal(principal));
        verify(jobRepository, times(1)).save(any());
    }
}
