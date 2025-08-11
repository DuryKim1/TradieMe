package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Controller for My-Quotes page.
 */
@Controller
public class MyQuotesController {
    Logger logger = LoggerFactory.getLogger(MyQuotesController.class);
    private final QuoteService quoteService;
    private final RenovationRecordService renovationRecordService;
    private final JobService jobService;
    private final UserService userService;
    private final TaskScheduler taskScheduler;
    private final EmailService emailService;

    @Autowired
    public MyQuotesController(QuoteService quoteService, RenovationRecordService renovationRecordService,
                              JobService jobService, UserService userService, TaskScheduler taskScheduler,
                              EmailService emailService) {
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
        this.userService = userService;
        this.taskScheduler = taskScheduler;
        this.emailService = emailService;
    }

    /**
     * Gets the My Quotes page template and fills in the sent and received quotes
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return thymeleaf template for the My Quotes page
     */
    @GetMapping("/my-quotes")
    public String getMyQuotesPage(Model model, Principal principal) {
        User user = userService.getUser(principal.getName());
        List<Quote> sentQuotes = quoteService.getQuotesByUserId(user.getId());
        List<RenovationRecord> records = renovationRecordService.getRenovationRecordsByOwner(principal.getName());
        List<Job> jobs = new ArrayList<>();
        for (RenovationRecord record : records) {
            jobs.addAll(record.getJobs());
        }
        List<Quote> receivedQuotes = quoteService.getQuotesByJobs(jobs);
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("sentQuotes", sentQuotes);
        model.addAttribute("receivedQuotes", receivedQuotes);
        return "myQuotesTemplate";
    }

    /**
     * Post mapping for accepting a quote
     * @param quoteId The id of the quote which is getting accepted
     * @param retract A boolean for if a quotes job should be retracted or not
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return Redirects user back to the my-quotes page
     */
    @PostMapping("/accept-quote")
    public String acceptQuote(@RequestParam(name = "quoteId") long quoteId,
                              @RequestParam(name = "retract") boolean retract,
                              Model model, Principal principal) {
        Quote quote = quoteService.findQuoteById(quoteId);
        Job job = quote.getJob();

        if (!Objects.equals(principal.getName(), job.getRenovationRecord().getUserEmail())) {
            return "error";
        }
        if (retract) {
            job.setIsPosted(false);
            jobService.addJob(job);
        }
        quote.setStatus("accepted");
        quoteService.addQuote(quote);

        User user = quote.getUser();
        String email = user.getEmail();
        taskScheduler.schedule(
                () -> emailService.sendQuoteAcceptedEmail(email, job),
                Instant.now()
        );
        return "redirect:/my-quotes";
    }

}
