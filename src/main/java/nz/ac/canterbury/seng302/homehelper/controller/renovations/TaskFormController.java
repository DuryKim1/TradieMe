package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Controller for the task form
 * This class links automatically with @link{TaskService} and @link{RenovationRecordService}
 */
@Controller
public class TaskFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;
    private final TaskService taskService;

    @Autowired
    public TaskFormController(RenovationRecordService renovationRecordService, TaskService taskService) {
        this.renovationRecordService = renovationRecordService;
        this.taskService = taskService;
    }

    /**
     * Gets the form for creating a new task for a renovation record
     * @param renoId ID of the renovation record that the task will belong to
     * @param renoName Name of the renovation record that the task will belong to
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf taskFormTemplate
     */
    @GetMapping("/my-renovations/create-task")
    public String getTemplate(@RequestParam(name = "id", required = false) long renoId,
                              @RequestParam(name = "name", required = false) String renoName,
                              Model model) {
        logger.info("GET /my-renovations/create-task");

        RenovationRecord record = renovationRecordService.getRenovationRecords()
                .stream()
                .filter(r -> (r.getName().equals(renoName))&&(r.getId().equals(renoId)))
                .findFirst()
                .orElse(null);
        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }

        model.addAttribute("renoId", renoId);
        model.addAttribute("renoName", renoName);
        model.addAttribute("renoRooms", "["+String.join("`", record.getRooms().stream().map(Room::getName).toList())+"]");
        model.addAttribute("descriptionLength", "0/512");
        return "taskFormTemplate";
    }

    /**
     * Posts the name, description, due date and selected renovation record rooms entered into the form
     * and creates a new task using them
     * @param taskName
     * @param taskDescription
     * @param taskDueDate
     * @param selectedRooms
     * @param renoId
     * @param renoName
     * @param model
     * @param request
     * @return
     */
    @PostMapping("/my-renovations/create-task")
    public String postNewTask(@RequestParam(name = "taskName") String taskName,
                              @RequestParam(name = "taskDescription") String taskDescription,
                              @RequestParam(name = "taskDueDate") String taskDueDate,
                              @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
                              @RequestParam(name = "id", required = false) long renoId,
                              @RequestParam(name = "name", required = false) String renoName,
                              Model model,
                              HttpServletRequest request) {
        logger.info("POST /CreateRenovation");
        RenovationRecord record = renovationRecordService.getRenovationRecords()
                .stream()
                .filter(r -> (r.getName().equals(renoName))&&(r.getId().equals(renoId)))
                .findFirst()
                .orElse(null);

        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }

        try{
            Task task;
            if (taskDueDate.isEmpty()) {
                task = new Task(taskName, taskDescription, null);
            } else {
                // Date format conversion from Stack Overflow: https://stackoverflow.com/questions/3469507/how-can-i-change-the-date-format-in-java
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date = dateFormat.parse(taskDueDate);
                dateFormat.applyPattern("dd/MM/yyyy");
                task = new Task(taskName, taskDescription, dateFormat.format(date));
            }

            taskService.validateTask(task);

            if (selectedRooms != null && !selectedRooms.isEmpty()) {
                String roomsDecoded = StringEscapeUtils.unescapeHtml4(selectedRooms); //ChatGpt code
                String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
                List<String> taskRoomNamesList = new ArrayList<>(Arrays.asList(roomsString.split("`")));

                for (String roomName : taskRoomNamesList) {
                    for (Room room : record.getRooms()) {
                        if (room.getName().equals(roomName)) {
                            room.setTask(task);
                        }
                    }
                }
            }
            task.setRenovationRecord(record);
            taskService.addTask(task);

            return "redirect:/my-renovations/details?name="+new URI(null, null, record.getName(), null).toASCIIString()+"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException | ParseException e) {
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("renoRooms", "["+String.join("`", record.getRooms().stream().map(Room::getName).toList())+"]");
            model.addAttribute("taskName", taskName);
            model.addAttribute("taskDescription", taskDescription);
            model.addAttribute("descriptionLength", taskDescription.length()+"/512");
            model.addAttribute("taskDueDate", taskDueDate);
            model.addAttribute("selectedRooms", selectedRooms);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            return "taskFormTemplate";
        }
    }
}
