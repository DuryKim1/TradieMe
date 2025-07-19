package nz.ac.canterbury.seng302.homehelper.controller.renovations;


import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


import java.net.URI;
import java.net.URISyntaxException;
import java.security.Principal;
import java.text.ParseException;
import java.util.*;


/**
 * Controller for the job form
 * This class links automatically with @link{JobService} and @link{RenovationRecordService}
 */
@Controller
public class JobFormController {
    Logger logger = LoggerFactory.getLogger(JobFormController.class);

    private final RenovationRecordService renovationRecordService;
    private final JobService jobService;

    @Autowired
    public JobFormController(RenovationRecordService renovationRecordService, JobService jobService) {
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
    }

    /**
     * Gets the form for creating a new job for a renovation record
     * @param renoId ID of the renovation record that the job will belong to
     * @param renoName Name of the renovation record that the job will belong to
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf jobFormTemplate
     */
    @GetMapping("/my-renovations/create-job")
    public String getCreateJobForm(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "search", required = false) String search,
            Principal principal,
            Model model,
            HttpServletRequest request) {
        logger.info("GET /my-renovations/create-job");


        try {
            RenovationRecord record = renovationRecordService.getAndAuthenticateRecord(renoName, renoId, principal.getName());
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("descriptionLength", "0/512");
            model.addAttribute("search", search);
            return "jobFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the name, description, due date and selected renovation record rooms entered into the form
     * and creates a new job using them
     * @param jobName Job name entered into the form
     * @param jobDescription Job description entered into the form
     * @param jobType Job type entered into the form
     * @param jobDueDate Job due date entered into the form
     * @param jobStartDate Job start date entered into the form
     * @param selectedRooms Room names selected in the form
     * @param renoId ID of the renovation record the job will belong to
     * @param renoName Name of the renovation record the job will belong to
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf jobFormTemplate
     */
    @PostMapping("/my-renovations/create-job")
    public String postNewJob(
            @RequestParam(name = "newJobName") String jobName,
            @RequestParam(name = "jobDescription") String jobDescription,
            @RequestParam(name = "jobType") String jobType,
            @RequestParam(name = "jobDueDate") String jobDueDate,
            @RequestParam(name = "jobStartDate") String jobStartDate,
            @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "search", required = false) String search,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/create-job");

        RenovationRecord record = renovationRecordService.getAndAuthenticateRecord(renoName, renoId, principal.getName());
        try {
            Job job = new Job(jobName, jobDescription, jobDueDate, jobStartDate);
            job.setType(jobType);
            jobService.validateJob(job);


            if (selectedRooms != null && !selectedRooms.isEmpty()) {
                List<String> jobRoomNamesList = splitRoomNamesString(selectedRooms);
                jobService.addJobRooms(record, job, jobRoomNamesList);
            }

            job.setRenovationRecord(record);
            jobService.addJob(job);

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId()
                    +"&search="+search;
        } catch (IllegalArgumentException | URISyntaxException | ParseException e) {
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("renoRooms", "[" + String.join("`",
                    record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("newJobName", jobName);
            model.addAttribute("jobDescription", jobDescription);
            model.addAttribute("descriptionLength", jobDescription.codePointCount(0, jobDescription.length())  + "/512");
            model.addAttribute("jobType", jobType);
            model.addAttribute("jobDueDate", jobDueDate);
            model.addAttribute("jobStartDate", jobStartDate);
            model.addAttribute("jobRooms", selectedRooms);
            model.addAttribute("search", search);

            setErrorMessages(model, e.getMessage());

            return "jobFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Gets the details of a renovation record job and displays them in the input fields of an edit form
     * @param renoId ID of the renovation record
     * @param renoName Name of the renovation record
     * @param jobId ID of the job
     * @param jobName Name of the job
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf jobFormTemplate
     */
    @GetMapping("/my-renovations/edit-job")
    public String getEditJobForm(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "jobName") String jobName,
            @RequestParam(name = "search", required = false) String search,
            Model model,
            Principal principal,
            HttpServletRequest request) {
        logger.info("GET /my-renovations/edit-job");

        try {
            RenovationRecord record = renovationRecordService.getAndAuthenticateRecord(renoName, renoId, principal.getName());
            Job job = jobService.getAndAuthenticateJob(jobName, jobId, record);

            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("jobId", jobId);
            model.addAttribute("jobName", jobName);
            model.addAttribute("jobIcon", job.getIcon());
            model.addAttribute("newJobName", jobName);
            model.addAttribute("jobDescription", job.getDescription());
            model.addAttribute("descriptionLength", job.getDescription().codePointCount(0, job.getDescription().length()) + "/512");
            model.addAttribute("jobType", job.getType());
            model.addAttribute("jobDueDate", job.getDueDate());
            model.addAttribute("jobStartDate", job.getStartDate());
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("jobRooms", job.getRooms().stream().map(Room::getName).toList());
            model.addAttribute("mode", "edit");
            model.addAttribute("search", search);

            return "jobFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the name, description, due date, and selected rooms entered into the edit form
     * and changes the details of the renovation record job
     * @param renoId ID of the renovation record
     * @param renoName Name of the renovation record
     * @param jobId ID of the job
     * @param oldJobName Name of the job before being updated
     * @param newJobName Name of the job after being updated
     * @param jobDescription Job description entered into the form
     * @param jobType Job type entered into the form
     * @param jobDueDate Job due date entered into the form
     * @param jobStartDate Job start date entered into the form
     * @param selectedRooms Room names selected in the form
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf jobFormTemplate
     */
    @PostMapping("/my-renovations/edit-job")
    public String postEditJob(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "jobName") String oldJobName,
            @RequestParam(name = "newJobName") String newJobName,
            @RequestParam(name = "jobDescription") String jobDescription,
            @RequestParam(name = "jobType") String jobType,
            @RequestParam(name = "jobDueDate") String jobDueDate,
            @RequestParam(name = "jobStartDate") String jobStartDate,
            @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
            @RequestParam(name = "search", required = false) String search,
            Model model,
            Principal principal) {
        logger.info("POST /my-renovations/edit-job");

        RenovationRecord record = null;
        Job job = null;
        try {
            record = renovationRecordService.getAndAuthenticateRecord(renoName, renoId, principal.getName());
            job = jobService.getAndAuthenticateJob(oldJobName, jobId, record);

            jobService.editJob(job, newJobName, jobDescription, jobType, jobDueDate, jobStartDate);

            if (selectedRooms != null && !selectedRooms.isEmpty()) {
                List<String> jobRoomNamesList = splitRoomNamesString(selectedRooms);
                jobService.editJobRooms(record, job, jobRoomNamesList);
            }

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId()
                    +"&search="+search;
        } catch (IllegalArgumentException | URISyntaxException | ParseException e) {
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("jobId", jobId);
            model.addAttribute("jobName", job.getName());
            model.addAttribute("jobIcon", job.getIcon());
            model.addAttribute("newJobName", newJobName);
            model.addAttribute("jobDescription", jobDescription);
            model.addAttribute("descriptionLength", jobDescription.codePointCount(0, jobDescription.length()) + "/512");
            model.addAttribute("jobType", jobType);
            model.addAttribute("jobDueDate", jobDueDate);
            model.addAttribute("jobStartDate", jobStartDate);
            model.addAttribute("renoRooms", "[" + String.join("`",
                    record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("jobRooms", selectedRooms);
            model.addAttribute("mode", "edit");
            model.addAttribute("search", search);

            setErrorMessages(model, e.getMessage());

            return "jobFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * @param jobName Name of the job
     * @param jobDescription Description of the job
     * @param jobStartDate Start date for the job
     * @param jobDueDate Due date for the job
     * @param jobId ID of the job
     * @param selectedRooms Renovation record rooms selected for the job
     * @param renoId Renovation record ID
     * @param renoName Renovation record name
     * @param principal The currently authenticated user
     * @param model map-like representation of data to be used in thymeleaf display
     * @return thymeleaf postJobTemplate
     */
    //TODO: add logic to post job
    @PostMapping("my-renovations/post-job")
    public String makeJobPublic(
            @RequestParam(name = "jobName") String jobName,
            @RequestParam(name = "jobDescription") String jobDescription,
            @RequestParam(name = "jobStartDate") String jobStartDate,
            @RequestParam(name = "jobDueDate") String jobDueDate,
            @RequestParam(name = "jobId") Long jobId,
            @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "renoName") String renoName,
            @RequestParam(name = "search", required = false) String search,
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations/post-job");

        RenovationRecord record = renovationRecordService.getAndAuthenticateRecord(renoName, renoId, principal.getName());
        Job job = jobService.getAndAuthenticateJob(jobName, jobId, record);

        try {
            model.addAttribute("jobName", jobName);
            model.addAttribute("jobDescription", jobDescription);
            model.addAttribute("jobStartDate",jobStartDate);
            model.addAttribute("jobDueDate", jobDueDate);
            model.addAttribute("jobId", job.getId());
            model.addAttribute("selectedRooms", selectedRooms);
            model.addAttribute("id", record.getId());
            model.addAttribute("name", record.getName());
            model.addAttribute("search", search);
            return "postJobTemplate";

        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Splits string of room names into a list
     * @param rooms string of room names
     * @return list of room name strings
     */
    private List<String> splitRoomNamesString(String rooms) {
        String roomsDecoded = StringEscapeUtils.unescapeHtml4(rooms); //ChatGpt code
        String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
        List<String> roomNamesList = Arrays.stream(roomsString.split("`"))
                .filter(room -> !room.isBlank())
                .toList();
        return roomNamesList;
    }

    /**
     * Sets error messages for the add/edit job form
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param allErrorMessages String of all error messages wanting to be displayed
     */
    private void setErrorMessages(Model model, String allErrorMessages) {
        List<String> errorMessages = jobService.getErrorMessages(allErrorMessages);
        model.addAttribute("newJobNameErrorMessage", errorMessages.get(0));
        model.addAttribute("jobDescriptionErrorMessage", errorMessages.get(1));
        model.addAttribute("jobDueDateErrorMessage", errorMessages.get(2));
        model.addAttribute("jobStartDateErrorMessage", errorMessages.get(3));
    }
}
