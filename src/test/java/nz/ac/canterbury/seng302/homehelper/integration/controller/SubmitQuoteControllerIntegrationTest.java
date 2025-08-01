package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.job.SubmitQuoteController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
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
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@ActiveProfiles("test")
public class SubmitQuoteControllerIntegrationTest {
    @Autowired
    private SubmitQuoteController submitQuoteController;
    @Autowired
    private QuoteService quoteService;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;
    @MockBean
    private QuoteRepository quoteRepository;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private Principal principal;
    @MockBean
    private EmailService emailService;

    private MockMvc mockMvc;
    private Job job;
    private User user;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(submitQuoteController).build();
        job = new Job("Job", "Job", null, null);
        job.setId(1L);
        user = new User("jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        when(jobRepository.findById(Mockito.anyLong())).thenReturn(Optional.ofNullable(job));
        when(userRepository.findByEmailContainingIgnoreCase(Mockito.anyString())).thenReturn(user);
        when(principal.getName()).thenReturn("jane@doe.nz");
    }

    @Test
    public void postSubmitQuote_ValidDetailsEntered_QuoteIsCreated() throws Exception {
        mockMvc.perform(post("/submit-quote")
                .param("jobId", job.getId().toString())
                .param("price", "2")
                .param("workTime", "10h")
                .param("email", "jane@doe.nz")
                .param("phoneNumber", "1234")
                .param("description", "Hi")
                .principal(principal))
                .andExpect(view().name("redirect:/my-renovations/job-details?jobId=" + job.getId()));

        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
        Mockito.verify(quoteRepository).save(quoteCaptor.capture());
        Quote capturedQuote = quoteCaptor.getValue();
        Assertions.assertEquals("2", capturedQuote.getPrice());
        Assertions.assertEquals("10h", capturedQuote.getWorkTime());
        Assertions.assertEquals("jane@doe.nz", capturedQuote.getEmail());
        Assertions.assertEquals("1234", capturedQuote.getPhoneNumber());
        Assertions.assertEquals("Hi", capturedQuote.getDescription());
    }
}
