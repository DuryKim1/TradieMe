package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobDetailsController;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobListingController;
import nz.ac.canterbury.seng302.homehelper.controller.job.SubmitQuoteController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class SubmitQuoteFeature {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobListingController jobListingController;
    @Autowired
    private JobDetailsController jobDetailsController;
    @Autowired
    private SubmitQuoteController submitQuoteController;
    private Model model;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private UserService userService;
    @Autowired
    private Principal principal;

    private Job postedJob;
    private RenovationRecord record;
    private User user;

    @Before
    public void setup() {
        when(principal.getName()).thenReturn("jane@doe.nz");
    }

    @Given("I am on the Available Jobs page")
    public void i_am_on_the_available_jobs_page() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(jobListingController).build();

        mockMvc.perform(get("/job-listings")
                        .param("job-page", "1")
                        .principal(principal))
                .andExpect(view().name("jobListingPage"));
    }

    @When("I go to the details page of a posted job")
    public void i_go_to_the_details_page_of_a_posted_job() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(jobDetailsController).build();

        postedJob = new Job("Job", "Job", "02/02/2026", "01/01/2026");
        record = new RenovationRecord("Record", "Record", List.of(), "jane@doe.nz");
        user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        postedJob.setId(1L);
        postedJob.setIsPosted(true);
        postedJob.setExpenses(null);
        postedJob.setRenovationRecord(record);
        userService.addUser(user);
        renovationRecordService.addRenovationRecord(record);
        jobService.addJob(postedJob);

        assertEquals(postedJob.getName(), jobService.getJobById(postedJob.getId()).getName());

        mockMvc.perform(get("/my-renovations/job-details")
                        .param("jobId", "1")
                        .param("expense-page", "1")
                        .param("fromSearch", "true")
                        .principal(principal))
                .andExpect(view().name("jobDetailsTemplate"));
    }

    @Then("I can see the Submit Quote button")
    public void i_can_see_the_submit_quote_button() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(submitQuoteController).build();

        mockMvc.perform(get("/submit-quote"))
                .andExpect(view().name("submitQuoteTemplate"));
    }
}
