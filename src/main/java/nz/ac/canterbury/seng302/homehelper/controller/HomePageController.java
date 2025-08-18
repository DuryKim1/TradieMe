package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

/**
 * Controller for the home page
 */
@Controller
public class HomePageController {
    Logger logger = LoggerFactory.getLogger(HomePageController.class);

    private final RenovationRecordService renovationRecordService;
    private final UserService userService;
    private final JobService jobService;

    public HomePageController(RenovationRecordService renovationRecordService, UserService userService, JobService jobService) {
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
        this.jobService = jobService;
    }

    /**
     * Redirects GET default url '/' to '/demo'
     * @return redirect to /demo
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");
        return "redirect:./home";
    }

    /**
     * Gets the thymeleaf page representing the /demo page (a basic welcome screen with some links)
     * @param name url query parameter of user's name
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf homepage
     */
    @GetMapping("/home")
    public String getLoggedInHomePage(
            @RequestParam(name = "name", required = false, defaultValue = "World") String name,
            Principal principal,
            Model model) {
        logger.info("GET /home");
        model.addAttribute("loggedIn", principal != null);
        if (principal != null) {
            User user = userService.getUser(principal.getName());
            if (user != null && user.getVerificationCode() != null) {
                return "redirect:/registration-code";
            }
            List<RenovationRecord> recentRenovations = userService.getRecentRenovations(user);
            List<Job> recommendedPostedJobs = jobService.getRecommendedPostedJobs(user);
            model.addAttribute("name", name);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("recommendedJobs", jobService.getJobCards(userService, recommendedPostedJobs));
            model.addAttribute("recentRenovations", renovationRecordService.getRenovationRecordCards(userService, recentRenovations));
            if (user != null && user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }
        }
        return "homepage";
    }
}
