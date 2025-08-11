package nz.ac.canterbury.seng302.homehelper.controller.quote;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Comparator;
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

    private final List<String> QUOTES_STATES = List.of("pending", "accepted", "rejected");

    @Autowired
    public MyQuotesController(QuoteService quoteService, RenovationRecordService renovationRecordService,
                              JobService jobService, UserService userService) {
        this.quoteService = quoteService;
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
        this.userService = userService;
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
            @RequestParam(name = "sentPage", required = false) Integer sentPage,
            @RequestParam(name = "receivedPage", required = false) Integer receivedPage,
            Model model,
            Principal principal) {
        if (status != null && !QUOTES_STATES.contains(status.toLowerCase())) {
            status = null;
        } else if (status != null) {
            status = status.toLowerCase();
        }
        User user = userService.getUser(principal.getName());
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("sentQuotes", PaginationUtil.getPage(quoteService.getSentQuotes(user.getEmail(), status), sentPage, 15));
        model.addAttribute("receivedQuotes", quoteService.getReceivedQuotes(user.getEmail(), status));
        model.addAttribute("status", status == null ? "Filter Status" : status);

        sentPage = sentPage == null ? 1 : sentPage;
        model.addAttribute("sentResults", PaginationUtil.getPageNumbers(quoteService.getSentQuotes(user.getEmail(), status).size(), 15));
        model.addAttribute("sentPage", sentPage);
        model.addAttribute("lastPageSent", PaginationUtil.getLastPageNumber(quoteService.getSentQuotes(user.getEmail(), status).size(), 15));

        return "myQuotesTemplate";
    }
}
