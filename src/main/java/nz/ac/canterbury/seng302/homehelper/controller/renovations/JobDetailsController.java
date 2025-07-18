package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class JobDetailsController {
    private final JobService jobService;
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public JobDetailsController(JobService jobService, RenovationRecordService renovationRecordService, UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }
    @GetMapping("/my-renovations/job-details")
    public String getJobDetailsPage(
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "jobName") String jobName,
            Model model,
            Principal principal) {

        Job job = jobService.getJobById(jobId);

        model.addAttribute("job", job);
        model.addAttribute("renovationRecord", job.getRenovationRecord());

        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("loggedIn", principal != null);
        String email = principal.getName();
        User user = userService.getUser(email);
        if (user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        }

        return "jobDetailsTemplate";
    }
}
