package nz.ac.canterbury.seng302.homehelper.controller.job;

import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/**
 * Controller that manages the job listing page and job listings queries eg. filters and pagination for jobs
 */
@Controller
public class JobListingController {
    Logger logger = LoggerFactory.getLogger(JobListingController.class);

    private JobService jobService;
    private RenovationRecordService renovationRecordService;
    private UserService userService;

    /**
     * Constructor for the Job listings controller. This sets up the services used for
     * fetching and displaying users posted jobs.
     * @param jobService fetches jobs from the job repo
     * @param renovationRecordService is used to find the locations of jobs.
     * @param userService used to find info about the users that own/post jobs
     */
    @Autowired
    public JobListingController(
            JobService jobService,
            RenovationRecordService renovationRecordService,
            UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    /**
     * This provides the details that are to be displayed on the job listings page.
     * @param principal the logged-in users info
     * @param model the model which is passed to the front end to extract info
     * @return the job listing page template.
     */
    @GetMapping("/job-listings")
    public String getJobListing(
            Principal principal,
            HttpSession session,
            Model model) {
        logger.info("get /job-listings");
        User user = userService.getUser(principal.getName());
        session.removeAttribute("jobListingPageUrl");
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("jobs", jobService.getJobCards(userService));
        if (user != null && user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        }
        return "jobListingPage";
    }
}
