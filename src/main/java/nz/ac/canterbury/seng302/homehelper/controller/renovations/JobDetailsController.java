package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.ExpenseService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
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
import java.util.List;

@Controller
public class JobDetailsController {
    private final ExpenseService expenseService;
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final JobService jobService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public JobDetailsController(JobService jobService, RenovationRecordService renovationRecordService, UserService userService, ExpenseService expenseService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
        this.expenseService = expenseService;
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
            Model model,
            Principal principal) {
        logger.info("GET /my-renovations/job-details");

        try {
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

            model.addAttribute("job", job);
            model.addAttribute("renovationRecord", job.getRenovationRecord());
            model.addAttribute("icons", JobService.ICON_LIST);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("totalExpenses", allExpenses.size());
            model.addAttribute("totalCost", totalCost);
            model.addAttribute("expenses", expenseSlice.getContent());
            model.addAttribute("pages", pages);
            model.addAttribute("expensePage", expensePage);
            model.addAttribute("lastPage", expenseService.getNumPages(allExpenses));
            model.addAttribute("loggedIn", principal != null);
            String email = principal.getName();
            User user = userService.getUser(email);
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
     * Posts the expense page number the user has inputted, validates the number
     * then redirects to the corresponding job page
     * @param jobId ID of the job
     * @param currentPageNumber Current job page the user is on
     * @param newPageNumber Job page number the user wants to go to
     * @param principal The currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationDetailsTemplate
     */
    @PostMapping("/my-renovations/job-details")
    public String postExpensePageNumber(
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "expense-page", defaultValue = "1") Integer currentPageNumber,
            @RequestParam(name = "pageNumber") Integer newPageNumber,
            Model model,
            Principal principal) {
        logger.info("POST /my-renovations/job-details");

        try {
            Job job = jobService.getJobById(jobId);
            List<Integer> pages = expenseService.getPageList(currentPageNumber, job.getExpenses());

            if (expenseService.pageNumberIsInExpensePageList(pages, newPageNumber)) {
                currentPageNumber = newPageNumber;
            }

            return "redirect:/my-renovations/job-details?jobId="
                    +new URI(null, null, job.getId().toString(), null).toASCIIString()
                    +"&expense-page="+currentPageNumber;
        } catch (Exception e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }
}
