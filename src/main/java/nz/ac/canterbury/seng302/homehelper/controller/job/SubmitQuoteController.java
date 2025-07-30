package nz.ac.canterbury.seng302.homehelper.controller.job;

import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class SubmitQuoteController {
    Logger logger = LoggerFactory.getLogger(RegistrationFormController.class);

    private final QuoteService quoteService;
    private final JobService jobService;
    private final UserService userService;

    @Autowired
    public SubmitQuoteController(QuoteService quoteService, JobService jobService, UserService userService) {
        this.quoteService = quoteService;
        this.jobService = jobService;
        this.userService = userService;
    }

    @GetMapping("/submit-quote")
    public String getSubmitQuoteForm(@RequestParam(name = "jobId") long jobId,
                                     Model model) {
        model.addAttribute("jobId", jobId);
        return "submitQuoteTemplate";
    }

    @PostMapping("/submit-quote")
    public String postSubmitQuoteForm(@RequestParam(name = "jobId") long jobId,
                                      @RequestParam(name = "price") String price,
                                      @RequestParam(name = "workTime") String workTime,
                                      @RequestParam(name = "email") String email,
                                      @RequestParam(name = "phoneNumber") String phoneNumber,
                                      @RequestParam(name = "description") String description,
                                      Model model,
                                      Principal principal) {
        logger.info("POST /submit-quote");

        Job job = jobService.getJobById(jobId);
        Quote quote = new Quote(price, workTime, email, phoneNumber, description);
        quote.setJob(job);
        String userEmail = principal.getName();
        User user = userService.getUser(userEmail);
        quote.setUser(user);
        quoteService.addQuote(quote);
        return "redirect:/my-renovations/job-details?jobId=" + jobId;
    }
}
