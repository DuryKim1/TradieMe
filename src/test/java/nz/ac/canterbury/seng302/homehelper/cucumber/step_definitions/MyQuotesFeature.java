package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.MyQuotesController;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobListingController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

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
    private MyQuotesController myQuotesController;
    @Autowired
    private JobListingController jobListingController;

    private Job postedJob;
    private RenovationRecord record;
    private User user;

    @Before
    public void beforeAll() {
        when(principal.getName()).thenReturn("jane@doe.nz");

        postedJob = new Job("Job", "Job", "02/02/2026", "01/01/2026");
        record = new RenovationRecord("Record", "Record", List.of(), "jane@doe.nz");
        user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        postedJob.setId(1L);
        postedJob.setIsPosted(true);
        postedJob.setExpenses(null);
        postedJob.setRenovationRecord(record);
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

        renovationRecordService.addRenovationRecord(record);
        jobService.addJob(postedJob);

        mockMvc.perform(post("/submit-quote")
                .param("jobId", postedJob.getId().toString())
                .param("price", "2")
                .param("workTime", "10")
                .param("email", "jane@doe.nz")
                .param("phoneNumber", "123456789")
                .param("description", "MyQuotes")
                .principal(principal));
    }

    @Then("I can see a list that contains that quote")
    public void i_can_see_a_list_that_contains_that_quote() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();

        List<Quote> capturedQuotes = quoteRepository.findAllByDescription("MyQuotes");
        System.out.println(capturedQuotes);
        System.out.println(quoteRepository.findAll());

        MvcResult mvcResult = mockMvc.perform(get("/my-quotes")
                        .principal(principal))
                .andExpect(view().name("myQuotesTemplate"))
                .andReturn();

        List<Quote> quotes = (List<Quote>) mvcResult.getModelAndView().getModel().get("sentQuotes");
        Assertions.assertNotNull(quotes);
        System.out.println(quotes);
    }
}
