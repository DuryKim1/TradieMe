package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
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
import java.util.List;

@Controller
public class JobDetailsController {
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final JobService jobService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public JobDetailsController(JobService jobService, RenovationRecordService renovationRecordService, UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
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
            Model model,
            Principal principal) {
        logger.info("GET /my-renovations/job-details");

        try {
            Job job = jobService.getJobById(jobId);
            List<Expense> expenses = job.getExpenses();
            double totalCost = expenses.stream().mapToDouble(e -> Double.parseDouble(e.getCost()))
                            .sum();

            model.addAttribute("job", job);
            model.addAttribute("renovationRecord", job.getRenovationRecord());
            model.addAttribute("icons", JobService.ICON_LIST);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("expenses", expenses);
            model.addAttribute("totalCost", totalCost);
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
}
