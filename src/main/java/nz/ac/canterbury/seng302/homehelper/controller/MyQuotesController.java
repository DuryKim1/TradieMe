package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class MyQuotesController {
    private QuoteService quoteService;
    private RenovationRecordService renovationRecordService;

    @Autowired
    public MyQuotesController(QuoteService quoteService, RenovationRecordService renovationRecordService) {
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
    }
    @GetMapping("/my-quotes")
    public String getMyQuotesPage(Model model, Principal principal) {

        List<Quote> quotes = quoteService.getAllQuotes();
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("sentQuotes", quotes);
        return "myQuotesTemplate";
    }
}
