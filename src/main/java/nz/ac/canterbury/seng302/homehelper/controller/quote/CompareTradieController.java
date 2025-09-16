package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Controller for the Compare Tradies page
 */
@Controller
public class CompareTradieController {
    Logger logger = LoggerFactory.getLogger(CompareTradieController.class);
    private final JobService jobService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public CompareTradieController(
            JobService jobService,
            RenovationRecordService renovationRecordService,
            UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    /**
     * Gets the compare tradies page that displays two tradies who have sent currently pending quotes to a user's renovation job
     * @param jobId ID of the job the tradies have sent quotes to
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf template for the compare tradies page
     */
    @GetMapping("/my-renovations/job-details/compare-tradies")
    public String getCompareTradiesPage(
            @RequestParam(name = "jobId") Long jobId,
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations/job-details/compare-tradies");

        User user = userService.getUser(principal.getName());
        try {
            Job job = jobService.getJobById(jobId);
            List<RenovationRecord> headerRecords = renovationRecordService.getRenovationRecordsByOwner(principal.getName());
            logger.info(job.getRenovationRecord().getUserEmail());
            logger.info(user.getEmail());
            if (!job.getRenovationRecord().getUserEmail().equals(user.getEmail())) {
                return getErrorPage(principal, model);
            }

            List<Quote> quotes = job.getQuotes();
            List<User> quoteSenders = new ArrayList<>();
            for (Quote quote : quotes) {
                if (!quoteSenders.contains(quote.getUser()) && Objects.equals(quote.getStatus(), "Pending")) {
                    quoteSenders.add(quote.getUser());
                }
            }
            User tradie1 = quoteSenders.get(0);
            User tradie2 = quoteSenders.get(1);
            Quote quote1 = null, quote2 = null;
            for (Quote quote : quotes) {
                if (quote.getUser() == tradie1) {
                    quote1 = quote;
                } else if (quote.getUser() == tradie2) {
                    quote2 = quote;
                }
            }
            model.addAttribute("user", user);
            model.addAttribute("loggedIn", true);
            model.addAttribute("renovationRecords", headerRecords);
            model.addAttribute("job", job);
            model.addAttribute("tradie1", tradie1);
            model.addAttribute("quote1", quote1);
            model.addAttribute("tradie2", tradie2);
            model.addAttribute("quote2", quote2);
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }
            return "compareTradiesTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            return getErrorPage(principal, model);
        }
    }

    /**
     * Gets the error page if invalid job ID found when going to the compare tradies page
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return error thymeleaf template
     */
    public String getErrorPage(Principal principal, Model model) {
        logger.info("GET error");
        User user = userService.getUser(principal.getName());
        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("user", user);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        return "error";
    }
}
