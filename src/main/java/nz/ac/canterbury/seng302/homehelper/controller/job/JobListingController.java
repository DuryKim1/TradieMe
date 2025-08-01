package nz.ac.canterbury.seng302.homehelper.controller.job;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.JobFilter;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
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
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Controller that manages the job listing page and job listings queries eg. filters and pagination for jobs
 */
@Controller
public class JobListingController {
    Logger logger = LoggerFactory.getLogger(JobListingController.class);

    private JobService jobService;
    private RenovationRecordService renovationRecordService;
    private UserService userService;

    /**
     * Constructor for the Job listings controller. This sets up the services used for
     * fetching and displaying users posted jobs.
     * @param jobService fetches jobs from the job repo
     * @param renovationRecordService is used to find the locations of jobs.
     * @param userService used to find info about the users that own/post jobs
     */
    @Autowired
    public JobListingController(
            JobService jobService,
            RenovationRecordService renovationRecordService,
            UserService userService) {
        this.jobService = jobService;
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    /**
     * This provides the details that are to be displayed on the job listings page.
     * @param principal the logged-in users info
     * @param model the model which is passed to the front end to extract info
     * @return the job listing page template.
     */
    @GetMapping("/job-listings")
    public String getJobListing(
            @RequestParam(name = "job-page", defaultValue = "1") Integer jobPage,
            @RequestParam(name = "keywords-filter", required = false) String keywordsFilter,
            @RequestParam(name = "type-filter", required = false) String typeFilter,
            Principal principal,
            HttpSession session,
            Model model) {
        logger.info("get /job-listings");
        logger.info("typeFilter: {}", typeFilter);
        if (Objects.equals(typeFilter, "") || Objects.equals(typeFilter, "null")) {
            typeFilter = null;
        }
        JobFilter filter = new JobFilter( // TODO: add the rest of the filters
                keywordsFilter,
                typeFilter,
                null,
                null,
                null
        );
        User user = userService.getUser(principal.getName());
        jobService.setNumberOfJobs(9);
        Slice<Job> jobSlice = jobService.getJobPagesPosted(jobPage, filter);
        List<Integer> pages = jobService.getPageListPosted(jobPage, filter);

        if ((pages.isEmpty() && jobPage > pages.size() + 1) ||
                (!pages.isEmpty() && jobPage > pages.get(pages.size() - 1))) {
            throw new NullPointerException("Page number is above the range of available pages");
        }
        session.removeAttribute("jobListingPageUrl");
        model.addAttribute("loggedIn", true);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        model.addAttribute("jobs", jobService.getJobCards(userService, jobSlice));
        model.addAttribute("pages", pages);
        model.addAttribute("jobPage", jobPage);
        model.addAttribute("lastPage", jobService.getNumPagesPosted(filter));
        model.addAttribute("keywordsFilter", keywordsFilter != null ? keywordsFilter : "");
        model.addAttribute("typeFilter", typeFilter);
        if (user != null && user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        }
        return "jobListingPage";
    }

    /**
     * Posts the job page number the user has inputted, validates the number
     * then redirects to the corresponding job page
     * @param currentPageNumber Current job page the user is on
     * @param newPageNumber Job page number the user wants to go to
     * @param principal The currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationDetailsTemplate
     */
    @PostMapping("/job-listings")
    public String postJobPageNumber(
            @RequestParam(name = "job-page", defaultValue = "1") Integer currentPageNumber,
            @RequestParam(name = "pageNumber") Integer newPageNumber,
            @RequestParam(name = "keywords-filter", required = false) String keywordsFilter,
            @RequestParam(name = "type-filter", required = false) String typeFilter,
            Model model,
            Principal principal) {
        logger.info("POST /my-renovations/details");
        JobFilter filter = new JobFilter( // TODO: add the rest of the filters
                keywordsFilter,
                typeFilter,
                null,
                null,
                null
        );
        try {
            List<Integer> pages = jobService.getPageListPosted(currentPageNumber, filter);
            if (jobService.pageNumberIsInJobPageList(pages, newPageNumber)) {
                currentPageNumber = newPageNumber;
            }
            return String.format("redirect:/job-listings" +
                    "?job-page=%s" +
                    "&keywords-filter=%s",
                    currentPageNumber,
                    keywordsFilter != null ? keywordsFilter : ""
            );
        } catch (Exception e) {
            logger.warn(e.getMessage());
            model.addAttribute("pageNumberErrorMessage", e.getMessage());
            return "jobListingPage";
        }
    }
}
