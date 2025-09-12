package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;


import java.security.Principal;
import java.util.List;

import static org.mockito.Mockito.when;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class CompletedJobsTabFeature {
    @Autowired
    JobRepository jobRepository;
    @Autowired
    QuoteRepository quoteRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    RenovationRecordRepository renovationRecordRepository;
    @Autowired
    UserService userService;
    @Autowired
    RenovationRecordService renovationRecordService;
    @Autowired
    JobService jobService;

    private User user1;
    private User user2;
    private Principal principal1;
    private Principal principal2;
    private RenovationRecord record;
    private Job postedJob;
    private Quote quote;
    @Autowired
    private QuoteService quoteService;

    @Before("@CompletedJobsTabFeature")
    public void setup() {
        jobRepository.deleteAll();
        quoteRepository.deleteAll();
        userRepository.deleteAll();
        renovationRecordRepository.deleteAll();

        user1 = new User("John", "Doe", "john@doe.nz", "P4$$word", null, null);
        user1.setId(1L);
        user2 = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user2.setId(2L);
        userService.addUser(user1);
        userService.addUser(user2);
        when(principal1.getName()).thenReturn("john@doe.nz");
        when(principal2.getName()).thenReturn("jane@doe.nz");

        record = new RenovationRecord("Record", "Record", List.of(), "john@doe.nz");
        record.setCity("Auckland");
        record.setSuburb("Auckland Central");
        renovationRecordService.addRenovationRecord(record);

        postedJob = new Job("Job", "Job", "02/02/2026", "01/01/2026");
        postedJob.setId(1L);
        postedJob.setIsPosted(true);
        postedJob.setExpenses(null);
        postedJob.setRenovationRecord(record);
        jobService.addJob(postedJob);
        quote = new Quote();
        quote.setUser(user1);
        quote.setJob(postedJob);
    }

    @When("the renovator accepts my quote")
    public void the_renovator_accepts_my_job() throws Exception {
        quote.setStatus("Accepted");
    }

    @And("the renovator sets the job to completed")
    public void the_renovator_sets_the_job_to_completed() throws Exception {
        postedJob.setStatus("Completed");
    }

    @Then("the completed job is added to my profile")
    public void the_completed_job_is_added_to_my_profile() throws Exception {
        Assertions.assertEquals(userService.getCompletedJobsUserHasWorkedOn(user1.getId()), List.of(postedJob));
    }
}
