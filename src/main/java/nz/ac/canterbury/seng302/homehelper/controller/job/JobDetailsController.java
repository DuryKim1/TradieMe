package nz.ac.canterbury.seng302.homehelper.controller.job;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.security.Principal;
import java.util.Objects;
import java.util.List;

@Controller
public class JobDetailsController {
    private final ExpenseService expenseService;
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final JobService jobService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;
    private final QuoteService quoteService;

    @Autowired
    public JobDetailsController(JobService jobService, RenovationRecordService renovationRecordService, UserService userService,
                                ExpenseService expenseService, QuoteService quoteService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
        this.expenseService = expenseService;
        this.quoteService = quoteService;
    }

    /**
     * Gets the details about a renovation record job and displays the job's details
     * @param jobId ID of the job
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user
     * @return template for job details page
     */
    @GetMapping("/my-renovations/job-details")
    public String getJobDetailsPage(
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "expense-page", defaultValue = "1") Integer expensePage,
            @RequestParam(name = "quotes-page", defaultValue = "1") Integer quotesPage,
            @RequestParam(name = "fromSearch", required = false) boolean fromSearch,
            HttpSession session,
            HttpServletRequest request,
            Model model,
            Principal principal) {
        logger.info("GET /my-renovations/job-details");

        try {
            boolean publicUser = false;
            Job job = jobService.getJobById(jobId);
            List<Expense> allExpenses = job.getExpenses();
            double totalCost = allExpenses.stream().mapToDouble(e -> Double.parseDouble(e.getCost()))
                            .sum();

            Slice<Expense> expenseSlice = expenseService.getExpensePages(expensePage, job);
            List<Integer> pages = expenseService.getPageList(expensePage, allExpenses);

            if ((pages.isEmpty() && expensePage > pages.size() + 1) ||
                    (!pages.isEmpty() && expensePage > pages.get(pages.size() - 1))) {
                throw new NullPointerException("Page number is above the range of available pages");
            }
            if (!job.getRenovationRecord().getUserEmail().equals(principal.getName())) {
                publicUser = true;
            }
            if (session.getAttribute("jobListingPageUrl") == null) {
                session.setAttribute("jobListingPageUrl", request.getHeader("Referer"));
            }
            String userEmail = principal.getName();
            User user = userService.getUser(userEmail);
            if (quoteService.checkIfAlreadyQuoted(user, jobService.getJobById(jobId))) {
                model.addAttribute("quoted", true);
            } else {
                model.addAttribute("quoted", false);
            }
            model.addAttribute("job", job);
            model.addAttribute("renovationRecord", job.getRenovationRecord());
            model.addAttribute("publicUser", publicUser);
            model.addAttribute("icons", JobService.ICON_LIST);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("totalExpenses", allExpenses.size());
            model.addAttribute("totalCost", totalCost);
            model.addAttribute("expenses", expenseSlice.getContent());
            model.addAttribute("pages", pages);
            model.addAttribute("expensePage", expensePage);
            model.addAttribute("lastPage", expenseService.getNumPages(allExpenses));
            expensePage = expensePage == null ? 1 : expensePage;
            model.addAttribute("sentResults", PaginationUtil.getPageNumbers(expenseService.getExpensesByJobId(job.getId()).size(), 15));
            model.addAttribute("expensePage", expensePage);
            model.addAttribute("lastPageSent", PaginationUtil.getLastPageNumber(expenseService.getExpensesByJobId(job.getId()).size(), 15));
            model.addAttribute("sentQuotes", PaginationUtil.getPage(expenseService.getExpensesByJobId(job.getId()), expensePage, 15));
            quotesPage = quotesPage == null ? 1 : quotesPage;
            model.addAttribute("receivedResults", PaginationUtil.getPageNumbers(quoteService.getQuotesByJobId(job.getId()).size(), 12));
            model.addAttribute("quotesPage", quotesPage);
            model.addAttribute("lastPageReceived", PaginationUtil.getLastPageNumber(quoteService.getQuotesByJobId(job.getId()).size(), 12));
            model.addAttribute("receivedQuotes", PaginationUtil.getPage(quoteService.getQuotesByJobId(job.getId()), quotesPage, 12));
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("fromSearch", fromSearch);
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }
            return "jobDetailsTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * This post is used to update an icon of a job. After the icon is updated then
     * the user is sent back to the page they were on.
     * @param recordId the renovation that has the job. the job is not updated if the
     *               job does not belong to this reno.
     * @param jobId the id of the job.
     * @param selectedIcon string representing the html icon class
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the users authentication
     * @param request link requester to find the prev link
     * @return thymeleaf template
     */
    @PostMapping("/my-renovations/update-icon")
    public String updateJobIcon(
            @RequestParam(name = "recordId") long recordId,
            @RequestParam("jobId") Long jobId,
            @RequestParam("selectedIcon") String selectedIcon,
            Principal principal,
            Model model,
            HttpServletRequest request) {
        logger.info("POST /my-renovations/update-icon");

        try {
            RenovationRecord record = renovationRecordService.getRecordById(recordId);
            record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;

            if (record.getJobs().stream().filter(t -> Objects.equals(t.getId(), jobId)).findFirst().orElse(null) == null) {
                throw new NullPointerException("No job found with id " + jobId);
            }

            selectedIcon = selectedIcon.isEmpty() ? "" : selectedIcon.substring(1);
            jobService.editIcon(jobId, selectedIcon.isEmpty() ? null : selectedIcon);

            return "redirect:" + request.getHeader("Referer");
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * This post is used to update the status of a job
     * @param jobId ID of the job
     * @param newJobStatus new status the job will be set to
     * @param request HttpServletRequest of session
     * @return the redirect back to the users last page
     */
    @PostMapping("/my-renovations/update-job-status")
    public String updateJobStatus(@RequestParam(name = "jobId") long jobId,
                                  @RequestParam(name = "newJobStatus") String newJobStatus,
                                  HttpServletRequest request) {
        logger.info("POST /my-renovations/update-job-state");

        Job job = jobService.getJobById(jobId);
        jobService.editJobStatus(job, newJobStatus);

        return "redirect:" + request.getHeader("Referer");
    }

    /**
     * Posts the expense page number the user has inputted, validates the number
     * then redirects to the corresponding job page
     * @param jobId ID of the job
     * @param currentPageNumber Current job page the user is on
     * @param newPageNumber Job page number the user wants to go to
     * @param principal The currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationDetailsTemplate
     */
//    @PostMapping("/my-renovations/job-details")
//    public String postExpensePageNumber(
//            @RequestParam(name = "jobId") long jobId,
//            @RequestParam(name = "expense-page", defaultValue = "1") Integer currentPageNumber,
//            @RequestParam(name = "pageNumber") Integer newPageNumber,
//            @RequestParam(name = "fromSearch") boolean fromSearch,
//            Model model,
//            Principal principal) {
//        logger.info("POST /my-renovations/job-details");
//
//        try {
//            Job job = jobService.getJobById(jobId);
//            List<Integer> pages = expenseService.getPageList(currentPageNumber, job.getExpenses());
//
//            if (expenseService.pageNumberIsInExpensePageList(pages, newPageNumber)) {
//                currentPageNumber = newPageNumber;
//            }
//
//            return "redirect:/my-renovations/job-details?jobId="
//                    +new URI(null, null, job.getId().toString(), null).toASCIIString()
//                    +"&expense-page="+currentPageNumber +"&fromSearch=" +fromSearch;
//        } catch (Exception e) {
//            logger.warn(e.getMessage());
//            model.addAttribute("loggedIn", principal != null);
//            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
//            return "error";
//        }
//    }
}
