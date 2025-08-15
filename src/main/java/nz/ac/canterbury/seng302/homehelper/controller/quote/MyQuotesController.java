package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.controller.job.JobFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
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

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Instant;
import java.util.List;

/**
 * Controller for My-Quotes page.
 */
@Controller
public class MyQuotesController {
    Logger logger = LoggerFactory.getLogger(JobFormController.class);
    private QuoteService quoteService;
    private RenovationRecordService renovationRecordService;
    private JobService jobService;
    private UserService userService;
    private TaskScheduler taskScheduler;
    private final EmailService emailService;
    private final List<String> QUOTES_STATES = List.of("pending", "accepted", "rejected");

    @Autowired
    public MyQuotesController(QuoteService quoteService, RenovationRecordService renovationRecordService,
                              JobService jobService, UserService userService, TaskScheduler taskScheduler, EmailService emailService) {
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
        this.userService = userService;
        this.taskScheduler = taskScheduler;
        this.emailService = emailService;
    }

    /**
     * Gets the My Quotes page template and fills in the sent and received quotes
     * @param status a status filter is applied to the list of quotes. If the status
     *               is null or doesn't match a real status then the filter is ignored.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return thymeleaf template for the My Quotes page
     */
    @GetMapping("/my-quotes")
    public String getMyQuotesPage(
            @RequestParam(name = "status", required = false) String status,
            Model model,
            Principal principal) {

        logger.info("GET /my-quotes");

        if (status != null && !QUOTES_STATES.contains(status.toLowerCase())) {
            status = null;
        } else if (status != null) {
            status = status.toLowerCase();
        }
        User user = userService.getUser(principal.getName());
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("sentQuotes", quoteService.getSentQuotes(user.getEmail(), status));
        model.addAttribute("receivedQuotes", quoteService.getReceivedQuotes(user.getEmail(), status));
        model.addAttribute("status", status == null ? "Filter Status" : status);
        return "myQuotesTemplate";
    }

    /**
     * Used to retract quotes I have sent and sends retraction email to job owner
     * @param quoteId the id of the quote to be deleted
     * @param status the status of the page
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return thymeleaf template for my quotes page with retracted quote removed
     */
    @PostMapping("/my-quotes")
    public String postEditMyQuotesPage(
            @RequestParam(name = "quoteId", required = false) Long quoteId,
            @RequestParam(name = "status", required = false) String status,
            Model model,
            Principal principal) {
        logger.info("POST /my-quotes");


        if (status != null && !QUOTES_STATES.contains(status.toLowerCase())) {
            status = null;
        } else if (status != null) {
            status = status.toLowerCase();
        }
        User user = userService.getUser(principal.getName());
        String email = user.getEmail();
        Quote quote = quoteService.getQuote(email, status, quoteId);
        quoteService.retractQuote(quote);
        Job job = quote.getJob();
        model.addAttribute("sentQuotes", quoteService.getSentQuotes(user.getEmail(), status));
        model.addAttribute("receivedQuotes", quoteService.getReceivedQuotes(user.getEmail(), status));
        model.addAttribute("status", status == null ? "Filter Status" : status);
        if (status != null && !status.isBlank()) {
            taskScheduler.schedule(
                    () -> emailService.sendQuoteRetractedEmail(job, user),
                    Instant.now()
            );
            return "redirect:/my-quotes?status=" + URLEncoder.encode(status, StandardCharsets.UTF_8);
        }
        taskScheduler.schedule(
                () -> emailService.sendQuoteRetractedEmail(job, user),
                Instant.now()
        );
        return "redirect:/my-quotes";
    }

    /**
     * Post mapping for rejecting a quote
     * @param quoteId The id of the quote which is getting rejected
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return Redirects user back to the my-quotes page
     */
    @PostMapping("/reject-quote")
    public String rejectQuote(@RequestParam(name = "quoteId") long quoteId,
                              Model model, Principal principal) {
        Quote quote = quoteService.findQuoteById(quoteId);
        System.out.println(quote.getJob().getName() + "record: " + quote.getJob().getRenovationRecord().getUserEmail());
        System.out.println(principal.getName());
        if (quote.getJob().getRenovationRecord().getUserEmail().equals(principal.getName())) {
            System.out.println("Made it");
            Job job = quote.getJob();

            quote.setStatus("Rejected");
            quoteService.addQuote(quote);
            User user = quote.getUser();
            String email = user.getEmail();
            taskScheduler.schedule(
                    () -> emailService.sendQuoteRejectedEmail(email, job),
                    Instant.now()
            );

        }
        else {
            System.out.println("Didn't make it");
        }
        return "redirect:/my-quotes";
    }

}
