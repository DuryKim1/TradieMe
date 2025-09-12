package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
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

@Controller
public class CompareTradieController {
    Logger logger = LoggerFactory.getLogger(CompareTradieController.class);
    private final JobService jobService;
    private final QuoteService quoteService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public CompareTradieController(
            JobService jobService,
            QuoteService quoteService,
            RenovationRecordService renovationRecordService,
            UserService userService
    ) {
        this.jobService = jobService;
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    @GetMapping("/my-renovations/job-details/compare-tradies")
    public String getCompareTradiesPage(
            @RequestParam(name = "jobId") Long jobId,
            Principal principal,
            Model model
    ) {
        List<RenovationRecord> headerRecords;
        Job job;
        User user;
        try { // Don't let non owners into the compare page.
            user = userService.getUser(principal.getName());
            job = jobService.getJobById(jobId);
            headerRecords = renovationRecordService.getRenovationRecordsByOwner(principal.getName());
            if (job.getRenovationRecord().getUserEmail() != user.getEmail()) {
                return "error";
            }
        } catch (NullPointerException e) {
            return "redirect:/login";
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
    }
}
