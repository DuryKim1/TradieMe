package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for My-Quotes page.
 */
@Controller
public class MyQuotesController {
    private QuoteService quoteService;
    private RenovationRecordService renovationRecordService;
    private JobService jobService;
    private UserService userService;

    @Autowired
    public MyQuotesController(QuoteService quoteService, RenovationRecordService renovationRecordService,
                              JobService jobService, UserService userService) {
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
        this.userService = userService;
    }

    /**
     * Gets and adds the users information about their quotes (sent and received).
     * @param model The model where the info is added.
     * @param principal The currently logged-in user, to get their quotes.
     * @return a template of the my-quotes page.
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
}
