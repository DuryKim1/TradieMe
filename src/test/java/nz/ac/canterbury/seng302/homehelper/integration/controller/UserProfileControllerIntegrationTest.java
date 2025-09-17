package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.account.UserProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class UserProfileControllerIntegrationTest {
    @Autowired
    private UserProfileController userProfileController;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private Principal principal;

    private MockMvc mockMvc;
    private User user1;
    private User user2;
    private Job job;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileController).build();
        user1 = new User("John", "Doe", "john@doe.nz", "P4$$word", null, null);
        user1.setId(1L);
        user2 = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user2.setId(2L);
        when(principal.getName()).thenReturn("john@doe.nz");
        when(userRepository.findByEmailContainingIgnoreCase("john@doe.nz")).thenReturn(user1);
        when(userRepository.findByEmailContainingIgnoreCase("jane@doe.nz")).thenReturn(user2);
        when(userRepository.findUserById(user1.getId())).thenReturn(user1);
        when(userRepository.findUserById(user2.getId())).thenReturn(user2);

        job = new Job(null, null, null, null);
        job.setId(1L);
        job.setStatus("Completed");
        when(jobRepository.findById(job.getId())).thenReturn(Optional.of(job));
    }

    @Test
    public void getProfile_OwnUserIdGiven_OwnProfileReturned() throws Exception {
        mockMvc.perform(get("/profile")
                    .param("userId", user1.getId().toString())
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfileTemplate"))
                .andExpect(model().attribute("profileUser", user1))
                .andExpect(model().attribute("ownProfile", true));
    }

    @Test
    public void getProfile_DifferentUserIdGiven_DifferentProfileReturned() throws Exception {
        mockMvc.perform(get("/profile")
                        .param("userId", user2.getId().toString())
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfileTemplate"))
                .andExpect(model().attribute("profileUser", user2))
                .andExpect(model().attribute("ownProfile", false));
    }

    @Test
    public void addCompletedJobToProfile_JobNotInPortfolio_JobAddedToPortfolio() throws Exception {
        assertFalse(user1.getPortfolioJobs().contains(job));
        assertFalse(job.getPortfolioUsers().contains(user1));

        mockMvc.perform(post("/add-to-profile")
                    .param("userId", user1.getId().toString())
                    .param("jobId", job.getId().toString()))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(jobRepository).save(jobCaptor.capture());
        Mockito.verify(userRepository).save(userCaptor.capture());
        Job capturedJob = jobCaptor.getValue();
        User capturedUser = userCaptor.getValue();
        assertTrue(capturedJob.getPortfolioUsers().contains(user1));
        assertTrue(capturedUser.getPortfolioJobs().contains(job));
    }

    @Test
    public void addCompletedJobToProfile_JobInPortfolio_JobRemovedFromPortfolio() throws Exception {
        user1.addPortfolioJob(job);
        job.addPortfolioUser(user1);
        assertTrue(user1.getPortfolioJobs().contains(job));
        assertTrue(job.getPortfolioUsers().contains(user1));

        mockMvc.perform(post("/add-to-profile")
                        .param("userId", user1.getId().toString())
                        .param("jobId", job.getId().toString()))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(jobRepository).save(jobCaptor.capture());
        Mockito.verify(userRepository).save(userCaptor.capture());
        Job capturedJob = jobCaptor.getValue();
        User capturedUser = userCaptor.getValue();
        assertFalse(capturedJob.getPortfolioUsers().contains(user1));
        assertFalse(capturedUser.getPortfolioJobs().contains(job));
    }
}
