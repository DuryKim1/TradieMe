package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.job.JobListingController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.SliceImpl;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
public class JobListingsControllerIntegrationTest {
    @Autowired
    private UserService userService;
    @MockBean
    private UserRepository userRepository;
    @Autowired
    private JobService jobService;
    @MockBean
    private JobRepository jobRepository;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @Autowired
    private JobListingController jobListingController;

    private MockMvc mockMvc;
    private Principal principal;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final User testUser = new User("John", "Doe", "john@test.com", passwordEncoder.encode("P4$$word"), null, null);
    private final RenovationRecord testRenovationRecord = new RenovationRecord("test record", "test desc", new ArrayList<>(), testUser.getEmail());
    private final Job testJob = new Job("Test Job", "Test desc", "01/01/01", "01/01/01");

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(jobListingController).build();
        testUser.grantAuthority("ROLE_USER");
        testUser.setId(9999L);
        testJob.setIsPosted(true);
        principal = new UsernamePasswordAuthenticationToken(testUser.getEmail(), null, testUser.getAuthorities());

        testJob.setRenovationRecord(testRenovationRecord);
        testRenovationRecord.setJobs(List.of(testJob));

        when(renovationRecordRepository.findAll()).thenReturn(List.of(testRenovationRecord));
        when(jobRepository.findAllPostedSlice(any())).thenReturn(new SliceImpl<>(List.of(testJob)));
        when(jobRepository.findById(testJob.getId())).thenReturn(Optional.of(testJob));
        when(userRepository.findByEmailContainingIgnoreCase(testUser.getEmail())).thenReturn(testUser);
    }

    @Test
    void getJobListing_RepoHasJobs_JobsAreDisplayed() throws Exception {
        mockMvc.perform(get("/job-listings").param("job-page", "1")
                        .principal(principal))
                .andExpect(model().attributeDoesNotExist("tagErrorMessage"))
                .andExpect(model().attributeExists("jobs"));
    }
}
