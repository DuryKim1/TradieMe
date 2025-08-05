package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobDetailsController;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobListingController;
import nz.ac.canterbury.seng302.homehelper.controller.job.SubmitQuoteController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class JobFilterFeature {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JobService jobService;
    @Autowired
    private JobListingController jobListingController;
    @Autowired
    private Principal principal;
    private MvcResult mvcResult;

    private Job postedJob;
    private RenovationRecord record;
    private User user;

    @Before
    public void setup() {
        when(principal.getName()).thenReturn("jane@doe.nz");

        postedJob = new Job("Job", "Job\uD83D\uDE00", "02/02/2026", "01/01/2026");
        record = new RenovationRecord("Record", "Record", List.of(), "jane@doe.nz");
        user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        postedJob.setId(1L);
        postedJob.setIsPosted(true);
        postedJob.setExpenses(null);
        postedJob.setRenovationRecord(record);
    }
    @When("I enter {string} in the search bar and click filter results")
    public void i_enter_a_in_the_search_bar(String string) throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(jobListingController).build();

        mvcResult = mockMvc.perform(get("/job-listings")
                        .param("job-page", "1")
                        .param("keywords-filter", string)
                        .principal(principal))
                .andExpect(view().name("jobListingPage"))
                .andReturn();
    }
    @Then("I am shown only posted jobs whose name or description include {string}")
    public void i_am_shown_only_posted_jobs_whose_name_or_description_include_my(String string) {
        ModelAndView mav = mvcResult.getModelAndView();
        List<Job> jobs = ((List<JobCardInfo>) mav.getModel().get("jobs")).stream()
                .map(j -> jobService.getJobById(j.getJobId()))
                .collect(Collectors.toList());

        System.out.println(jobs);

        assertNotNull(jobs);
        for (Job job : jobs) {
            String name = job.getName().toLowerCase();
            String description = job.getDescription().toLowerCase();
            assertTrue(name.contains(string.toLowerCase()) || description.contains(string.toLowerCase()));
        }
    }
}
