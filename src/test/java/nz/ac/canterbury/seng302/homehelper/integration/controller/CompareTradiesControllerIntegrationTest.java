package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.quote.CompareTradieController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class CompareTradiesControllerIntegrationTest {
    @Autowired
    private CompareTradieController compareTradieController;
    @Autowired
    private JobService jobService;
    @Autowired
    private QuoteService quoteService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private UserService userService;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private QuoteRepository quoteRepository;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private Principal principal;

    private MockMvc mockMvc;
    private RenovationRecord testRecord;
    private Job testJob;
    private User testUser;
    private User quote1Sender;
    private User quote2Sender;
    private Quote quote1;
    private Quote quote2;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(compareTradieController).build();
        when(principal.getName()).thenReturn("jane@doe.nz");

        testRecord = new RenovationRecord("Record", "Record", List.of(), "jane@doe.nz");
        testRecord.setId(1L);
        testJob = new Job("Job", "Job", null, null);
        testJob.setId(1L);
        testJob.setRenovationRecord(testRecord);
        testJob.setIsPosted(true);
        testRecord.setJobs(List.of(testJob));
        testUser = new User("J", "D", "jane@doe.nz", "P4$$word", null, null);

        quote1Sender = new User("1", "last", "1@doe.nz", "P4$$word", null, null);
        quote2Sender = new User("2", "last", "2@doe.nz", "P4$$word", null, null);
        quote1 = new Quote("", "", quote1Sender.getEmail(), "", "");
        quote1.setUser(quote1Sender);
        quote2 = new Quote("", "", quote2Sender.getEmail(), "", "");
        quote2.setUser(quote2Sender);
        testJob.setQuotes(List.of(quote1, quote2));

        when(jobRepository.findById(testJob.getId())).thenReturn(Optional.ofNullable(testJob));
        when(userRepository.findByEmailContainingIgnoreCase(testUser.getEmail())).thenReturn(testUser);
    }

    @Test
    public void getCompareTradiesPage_ValidJobId_PageReturned() throws Exception {
        mockMvc.perform(get("/my-renovations/job-details/compare-tradies")
                    .param("jobId", "1")
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("compareTradiesTemplate"))
                .andExpect(model().attribute("job", testJob))
                .andExpect(model().attribute("tradie1", quote1Sender))
                .andExpect(model().attribute("quote1", quote1))
                .andExpect(model().attribute("tradie2", quote2Sender))
                .andExpect(model().attribute("quote2", quote2));
    }

    @Test
    public void getCompareTradiesPage_InvalidJobId_ErrorPageReturned() throws Exception {
        mockMvc.perform(get("/my-renovations/job-details/compare-tradies")
                        .param("jobId", "1111111111111")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }
}
