package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.quote.MyQuotesController;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobListingController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class MyQuotesFeature {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private Principal principal;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private JobService jobService;
    @Autowired
    private QuoteRepository quoteRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MyQuotesController myQuotesController;
    @Autowired
    private JobListingController jobListingController;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;
    @Autowired
    private QuoteService quoteService;

    @Autowired
    private EmailService emailService;

    private Job postedJob1;
    private Job postedJob2;
    private RenovationRecord record1;
    private RenovationRecord record2;
    private User user1;
    private User user2;
    private Quote quote;
    private ResultActions resultActions;

    @Before
    public void beforeAll() {
        userRepository.deleteAll();
        jobRepository.deleteAll();
        quoteRepository.deleteAll();
        renovationRecordRepository.deleteAll();

        when(principal.getName()).thenReturn("jane@doe.nz");

        postedJob1 = new Job("Job1", "Job1", "02/02/2026", "01/01/2026");
        postedJob2 = new Job("Job2", "Job2", "02/02/2026", "01/01/2026");
        record1 = new RenovationRecord("Record1", "Record1", List.of(), "jane@doe.nz");
        record2 = new RenovationRecord("Record1", "Record1", List.of(), "calan@meechang.nz");
        user1 = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user2 = new User("Calan", "Meechang", "calan@meechang.nz", "P4$$word", null, null);
//        user2.setId(1L);
        postedJob1.setId(1L);
        postedJob1.setIsPosted(true);
        postedJob1.setExpenses(null);
        postedJob1.setRenovationRecord(record1);
        postedJob2.setId(2L);
        postedJob2.setIsPosted(true);
        postedJob2.setExpenses(null);
        postedJob2.setRenovationRecord(record2);
        quote = new Quote("10", "10", "calan@meechang.nz", "1234567890", "quote");
        quote.setUser(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        quoteRepository.save(quote);


    }

    @Given("I am on the My Quotes Page")
    public void i_am_on_the_my_quotes_page() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();

        mockMvc.perform(get("/my-quotes")
                        .principal(principal))
                .andExpect(view().name("myQuotesTemplate"));
    }

    @When("I have created a quote for a job")
    public void i_have_created_a_quote_for_a_job() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(jobListingController).build();

        quoteRepository.deleteAll();
        renovationRecordService.addRenovationRecord(record2);
        jobService.addJob(postedJob2);

        mockMvc.perform(post("/submit-quote")
                .param("jobId", postedJob2.getId().toString())
                .param("price", "2")
                .param("workTime", "10")
                .param("email", "jane@doe.nz")
                .param("phoneNumber", "123456789")
                .param("description", "Test 1")
                .principal(principal));
    }

    @Then("I can see a list that contains my sent quote")
    public void i_can_see_a_list_that_contains_my_sent_quote() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();

        MvcResult mvcResult = mockMvc.perform(get("/my-quotes")
                        .principal(principal))
                .andExpect(view().name("myQuotesTemplate"))
                .andReturn();

        List<Quote> quotes = (List<Quote>) mvcResult.getModelAndView().getModel().get("receivedQuotes");
        Assertions.assertNotNull(quotes);
    }

    @When("Another user creates a quote for a job I own")
    public void Another_user_creates_a_quote_for_a_job_i_own() throws Exception {
        when(principal.getName()).thenReturn("calan@meechang.nz");
        mockMvc = MockMvcBuilders.standaloneSetup(jobListingController).build();

        renovationRecordService.addRenovationRecord(record1);
        jobService.addJob(postedJob1);

        mockMvc.perform(post("/submit-quote")
                .param("jobId", postedJob1.getId().toString())
                .param("price", "2")
                .param("workTime", "10")
                .param("email", "calan@meechang.nz")
                .param("phoneNumber", "123456789")
                .param("description", "Test 2")
                .principal(principal));
    }

    @Then("I can see a list that contains that received quote")
    public void i_can_see_a_list_that_contains_that_received_quote() throws Exception {
        when(principal.getName()).thenReturn("jane@doe.nz");

        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();

        MvcResult mvcResult = mockMvc.perform(get("/my-quotes")
                        .principal(principal))
                .andExpect(view().name("myQuotesTemplate"))
                .andReturn();

        List<Quote> quotes = (List<Quote>) mvcResult.getModelAndView().getModel().get("receivedQuotes");
        Assertions.assertNotNull(quotes);
    }

    @Then("I can reject their quote")
    public void i_can_reject_their_quote() throws Exception {

        userRepository.save(user2);
        quoteRepository.save(quote);

        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();
        MvcResult mvcResult = mockMvc.perform(post("/reject-quote")
                        .param("quoteId", quote.getId().toString())
                        .principal(principal))
                .andExpect(view().name("redirect:/my-quotes"))
                .andReturn();

        Assertions.assertEquals("Rejected", quoteService.findQuoteById(quote.getId()).getStatus());
    }

    @When("I reject their quote")
    public void i_reject_their_quote() throws Exception {
        userRepository.save(user2);
        quoteRepository.save(quote);

        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();
        MvcResult mvcResult = mockMvc.perform(post("/reject-quote")
                        .param("quoteId", quote.getId().toString())
                        .principal(principal))
                .andExpect(view().name("redirect:/my-quotes"))
                .andReturn();

        Assertions.assertEquals("Rejected", quoteService.findQuoteById(quote.getId()).getStatus());
    }

    @Then("They are sent an email")
    public void they_are_sent_an_email() throws Exception {
        Mockito.verify(emailService, Mockito.times(1)).sendQuoteRejectedEmail(any(), any());
    }
}
