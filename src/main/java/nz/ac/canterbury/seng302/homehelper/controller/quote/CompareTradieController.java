package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class CompareTradieController {
    Logger logger = LoggerFactory.getLogger(CompareTradieController.class);
    private final JobService jobService;
    private final QuoteService quoteService;

    @Autowired
    public CompareTradieController(JobService jobService, QuoteService quoteService) {
        this.jobService = jobService;
        this.quoteService = quoteService;
    }

    @GetMapping("/compare-tradies")
    public String getCompareTradiesPage(
            @RequestParam(name = "jobId") Long jobId,
            Model model
    ) {
        Job job = jobService.getJobById(jobId);
        List<Quote> quotes = job.getQuotes();
        List<User> quoteSenders = new ArrayList<>();
        for (Quote quote : quotes) {
            if (!quoteSenders.contains(quote.getUser())) {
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

        model.addAttribute("job", job);
        model.addAttribute("tradie1", tradie1);
        model.addAttribute("quote1", quote1);
        model.addAttribute("tradie2", tradie2);
        model.addAttribute("quote2", quote2);
        return "compareTradiesTemplate";
    }
}
