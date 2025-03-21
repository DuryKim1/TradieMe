package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Controller for the renovation record details page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class RenovationDetailsController {
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final RenovationRecordService renovationRecordService;
    private final TaskService taskService;

    @Autowired
    public RenovationDetailsController(RenovationRecordService renovationRecordService, TaskService taskService) {
        this.renovationRecordService = renovationRecordService;
        this.taskService = taskService;
    }

    /**
     * Gets the details of the renovation record with the associated ID and name and
     * displays the record's details on the page
     * @param model (map-like) representation of data to be used in thymeleaf display\
     * @param principal the currently authenticated user.
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @return thymeleaf renovationDetailsTemplate
     */
    @GetMapping("/my-renovations/details")
    public String getTemplate(
            @RequestParam(name = "name", required = false) String renoName,
            @RequestParam(name = "id", required = false) long renoId,
            @RequestParam(name = "task-page", required = false, defaultValue = "0") Integer taskPage,
            Principal principal,
            Model model) {
        RenovationRecord record = renovationRecordService.getRecordById(renoId);
        Pageable numTasksPageable = taskService.getTasks(taskPage);
        Slice<Task> taskSlice = taskService.getTaskPages(numTasksPageable, record);
        double numPages = Math.ceil((double) (record.getTasks().size()) /10);
        List<Integer> pages = IntStream.range(1, (int)numPages).boxed().toList();
        record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;
        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }
        logger.info("GET /my-renovations/details?name={}&id={}", renoName, renoId);
        model.addAttribute("renoName", record.getName());
        model.addAttribute("renoId", record.getId());
        model.addAttribute("renoDescription", record.getDescription());
        model.addAttribute("rooms", record.getRooms());
        model.addAttribute("tasks", taskSlice.getContent());
        model.addAttribute("pages", pages);
        model.addAttribute("taskPage", taskPage);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        return "renovationDetailsTemplate";
    }
}