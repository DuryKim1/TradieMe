package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.quote.MyQuotesController;
import nz.ac.canterbury.seng302.homehelper.controller.quote.SubmitQuoteController;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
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
    private RenovationRecordRepository renovationRecordRepository;
    @Autowired
    private SubmitQuoteController submitQuoteController;
    @Autowired
    private MyQuotesController myQuotesController;
    @Autowired
    private EmailService emailService;
    @Autowired
    private QuoteService quoteService;

    private Job postedJob1;
    private Job postedJob2;
    private RenovationRecord record1;
    private RenovationRecord record2;
    private User user1;
    private User user2;
    private Quote capturedQuote;

    @Before
    public void beforeAll() {
        quoteRepository.deleteAll();
        jobRepository.deleteAll();
        userRepository.deleteAll();

        Mockito.reset(emailService);

        postedJob1 = new Job("Job1", "Job1", "02/02/2026", "01/01/2026");
        postedJob2 = new Job("Job2", "Job2", "02/02/2026", "01/01/2026");
        record1 = new RenovationRecord("Record1", "Record1", List.of(), "jane@doe.nz");
        record2 = new RenovationRecord("Record1", "Record1", List.of(), "calan@meechang.nz");
        user1 = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user2 = new User("Calan", "Meechang", "calan@meechang.nz", "P4$$word", null, null);
        postedJob1.setIsPosted(true);
        postedJob1.setExpenses(null);
        postedJob1.setRenovationRecord(record1);
        postedJob2.setIsPosted(true);
        postedJob2.setExpenses(null);
        postedJob2.setRenovationRecord(record2);
        renovationRecordService.addRenovationRecord(record1);
        renovationRecordService.addRenovationRecord(record2);
        jobService.addJob(postedJob1);
        jobService.addJob(postedJob2);
        userService.addUser(user1);
        userService.addUser(user2);
    }

    @Given("I am on the My Quotes Page")
    public void i_am_on_the_my_quotes_page() throws Exception {
        when(principal.getName()).thenReturn("jane@doe.nz");

        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();

        mockMvc.perform(get("/my-quotes")
                        .principal(principal))
                .andDo(print())
                .andExpect(view().name("myQuotesTemplate"));
    }

    @When("I have created a quote for a job")
    public void i_have_created_a_quote_for_a_job() throws Exception {
        when(principal.getName()).thenReturn("jane@doe.nz");

        mockMvc = MockMvcBuilders.standaloneSetup(submitQuoteController).build();

        mockMvc.perform(post("/submit-quote")
                .param("jobId", postedJob2.getId().toString())
                .param("price", "2")
                .param("workTime", "10")
                .param("email", "jane@doe.nz")
                .param("phoneNumber", "123456789")
                .param("description", "Test 1")
                .principal(principal))
                .andDo(print());
    }

    @Then("I can see a list that contains my sent quote")
    public void i_can_see_a_list_that_contains_my_sent_quote() throws Exception {
        when(principal.getName()).thenReturn("jane@doe.nz");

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

        mockMvc = MockMvcBuilders.standaloneSetup(submitQuoteController).build();

        mockMvc.perform(post("/submit-quote")
                .param("jobId", postedJob1.getId().toString())
                .param("price", "2")
                .param("workTime", "10")
                .param("email", "calan@meechang.nz")
                .param("phoneNumber", "123456789")
                .param("description", "Test 2")
                .principal(principal)).andDo(print());

        capturedQuote = quoteRepository.findAllByDescription("Test 2").getFirst();
        Assertions.assertNotNull(capturedQuote.getJob());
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
        Assertions.assertFalse(quotes.isEmpty());
    }

    @Then("I can accept the quote and retract the job posting")
    public void i_can_accept_the_quote_and_retract_the_job_posting() throws Exception {
        when(principal.getName()).thenReturn("jane@doe.nz");

        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();
        quoteService.addQuote(capturedQuote);
        Quote quote = quoteRepository.findAllByDescription("Test 2").getFirst();
        Assertions.assertNotNull(quote);
//        Assertions.assertNotNull(quote.getJob());
        Assertions.assertNotNull(capturedQuote.getJob());
        mockMvc.perform(post("/accept-quote")
                        .param("quoteId", quote.getId().toString())
                        .param("retract", "true")
                        .principal(principal))
                .andExpect(status().is3xxRedirection());

        Assertions.assertFalse(jobService.getJobById(postedJob1.getId()).getIsPosted());
    }
}
