package nz.ac.canterbury.seng302.homehelper.controller.job;

import nz.ac.canterbury.seng302.homehelper.entity.JobCardInfo;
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
import java.util.ArrayList;
import java.util.List;

@Controller
public class JobListingController {
    Logger logger = LoggerFactory.getLogger(JobListingController.class);

    private JobService jobService;
    private RenovationRecordService renovationRecordService;
    private UserService userService;

    @Autowired
    public JobListingController(
            JobService jobService,
            RenovationRecordService renovationRecordService,
            UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    @GetMapping("/job-listings")
    public String getJobListing(
            Principal principal,
            Model model) {
        if (principal != null) {
            model.addAttribute("loggedIn", true);
            User user = userService.getUser(principal.getName());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            if (user != null && user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }
        }
        logger.warn("Starting job listing");
        List<JobCardInfo> jobCardInfoList = jobService.getJobCards(userService);
        logger.warn("Ending job listing");
        model.addAttribute("jobs", jobCardInfoList);
        return "jobListingPage";
    }
}
