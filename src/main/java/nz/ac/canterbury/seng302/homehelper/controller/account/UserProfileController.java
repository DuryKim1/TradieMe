package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
public class UserProfileController {
    private final UserRepository userRepository;
    private final QuoteRepository quoteRepository;
    private final JobRepository jobRepository;
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;
    private final RenovationRecordService renovationRecordService;

    @Autowired
    public UserProfileController(UserService userService, RenovationRecordService renovationRecordService, UserRepository userRepository, QuoteRepository quoteRepository, JobRepository jobRepository) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
        this.userRepository = userRepository;
        this.quoteRepository = quoteRepository;
        this.jobRepository = jobRepository;
    }

    /**
     * Gets the thymeleaf page for the /profile page of the website.
     * @param principal the currently authenticated user.
     * @param model the representation of data to be used in thymeleaf display
     * @return the userProfile html.
     */
    @GetMapping(value = "/profile")
    public String profile(@RequestParam(name = "userId", required = false) Long userId,
                          @RequestParam(name = "completedPage", defaultValue = "1") Integer completedPage,
                          Principal principal, Model model) {
        logger.info("GET /profile");

        String email = principal.getName();
        User viewingUser = userService.getUser(email);
        User profileUser = userService.getUserById(userId);

        if (profileUser == viewingUser) {
            model.addAttribute("ownProfile", true);
        } else {
            model.addAttribute("ownProfile", false);
        }
        model.addAttribute("profileUser", profileUser);
        if (profileUser.getProfilePicture() != null) {
            model.addAttribute("profileUserImage", "/profileImages/" + profileUser.getProfilePicture());
        }

//        completed Jobs shenanigans
        List<Job> completedJobs = userService.getCompletedJobsUserHasWorkedOn(userId);

        Slice<Job> completedJobsPage = userService.getCompletedJobSlice(completedPage, completedJobs);


        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("userId", userId);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(email));
        model.addAttribute("user", viewingUser);
        model.addAttribute("completedJobs", completedJobsPage);
        if (viewingUser.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + viewingUser.getProfilePicture());
        }

        return "userProfileTemplate";
    }
}
