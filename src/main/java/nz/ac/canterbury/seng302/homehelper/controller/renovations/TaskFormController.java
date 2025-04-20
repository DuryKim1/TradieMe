package nz.ac.canterbury.seng302.homehelper.controller.renovations;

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
import java.security.Principal;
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
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf taskFormTemplate
     */
    @GetMapping("/my-renovations/create-task")
    public String getCreateTaskForm(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations/create-task?name={}&id={}", renoName, renoId);

        try {
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("descriptionLength", "0/512");
            return "taskFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the name, description, due date and selected renovation record rooms entered into the form
     * and creates a new task using them
     * @param taskName Task name entered into the form
     * @param taskDescription Task description entered into the form
     * @param taskDueDate Task due date entered into the form
     * @param selectedRooms Room names selected in the form
     * @param renoId ID of the renovation record the task will belong to
     * @param renoName Name of the renovation record the task will belong to
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf taskFormTemplate
     */
    @PostMapping("/my-renovations/create-task")
    public String postNewTask(
            @RequestParam(name = "newTaskName") String taskName,
            @RequestParam(name = "taskDescription") String taskDescription,
            @RequestParam(name = "taskDueDate") String taskDueDate,
            @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/create-task?name={}&id={}", renoName, renoId);

        RenovationRecord record = null;
        try {
            record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;

            Task task;
            if (taskDueDate.isEmpty()) {
                task = new Task(taskName, taskDescription, null);
            } else if (taskDueDate.equals("Invalid")) {
                task = new Task(taskName, taskDescription, taskDueDate);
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
                List<String> taskRoomNamesList = Arrays.stream(roomsString.split("`"))
                        .filter(room -> !room.isBlank())
                        .toList();

                for (String roomName : taskRoomNamesList) {
                    for (Room room : record.getRooms()) {
                        if (room.getName().equals(roomName)) {
                            room.setTask(task);
                            task.getRooms().add(room);
                        }
                    }
                }
            }
            task.setRenovationRecord(record);
            taskService.addTask(task);

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException | ParseException e) {
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("newTaskName", taskName);
            model.addAttribute("taskDescription", taskDescription);
            model.addAttribute("descriptionLength", taskDescription.length() + "/512");
            model.addAttribute("taskDueDate", taskDueDate);
            model.addAttribute("taskRooms", selectedRooms);

            List<String> errorMessages = taskService.getErrorMessages(e.getMessage());
            model.addAttribute("newTaskNameErrorMessage", errorMessages.get(0));
            model.addAttribute("taskDescriptionErrorMessage", errorMessages.get(1));
            model.addAttribute("dueDateErrorMessage", errorMessages.get(2));

            return "taskFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Gets the details of a renovation record task and displays them in the input fields of an edit form
     * @param renoId ID of the renovation record
     * @param renoName Name of the renovation record
     * @param taskId ID of the task
     * @param taskName Name of the task
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf taskFormTemplate
     */
    @GetMapping("/my-renovations/edit-task")
    public String getEditTaskForm(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "taskId") long taskId,
            @RequestParam(name = "taskName") String taskName,
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations/edit-task?name={}&id={}&taskName={}&taskId={}", renoName, renoId, taskName, taskId);

        try {
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;
            Task task = taskService.getTasks()
                    .stream()
                    .filter(t -> (t.getName().equals(taskName)) && (t.getId().equals(taskId)))
                    .findFirst()
                    .orElse(null);

            if (task == null) {
                throw new NullPointerException("No task found with id " + taskId);
            }

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            String taskDueDate = null;
            if (task.getDueDate() != null) {
               Date date = dateFormat.parse(task.getDueDate());
               dateFormat.applyPattern("yyyy-MM-dd");
               taskDueDate = dateFormat.format(date);
            }

            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("taskId", taskId);
            model.addAttribute("taskName", taskName);
            model.addAttribute("newTaskName", taskName);
            model.addAttribute("taskDescription", task.getDescription());
            model.addAttribute("descriptionLength", task.getDescription().length() + "/512");
            model.addAttribute("taskDueDate", taskDueDate);
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("taskRooms", task.getRooms().stream().map(Room::getName).toList());
            model.addAttribute("mode", "edit");

            return "taskFormTemplate";
        } catch (NullPointerException | ParseException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the name, description, due date, and selected rooms entered into the edit form
     * and changes the details of the renovation record task
     * @param renoId ID of the renovation record
     * @param renoName Name of the renovation record
     * @param taskId ID of the task
     * @param oldTaskName Name of the task before being updated
     * @param taskName Name of the task after being updated
     * @param taskDescription Task description entered into the form
     * @param taskDueDate Task due date entered into the form
     * @param selectedRooms Room names selected in the form
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf taskFormTemplate
     */
    @PostMapping("/my-renovations/edit-task")
    public String postEditTask(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "taskId") long taskId,
            @RequestParam(name = "taskName") String oldTaskName,
            @RequestParam(name = "newTaskName") String taskName,
            @RequestParam(name = "taskDescription") String taskDescription,
            @RequestParam(name = "taskDueDate") String taskDueDate,
            @RequestParam(name = "selectedRooms", required = false) String selectedRooms,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/edit-task?name={}&id={}&taskName={}&taskId={}", renoName, renoId, oldTaskName, taskId);

        RenovationRecord record = null;
        Task task = null;
        try {
            record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;
            task = taskService.getTasks()
                    .stream()
                    .filter(t -> (t.getId().equals(taskId)))
                    .findFirst()
                    .orElse(null);

            if (task == null) {
                throw new NullPointerException("No task found with id " + taskId);
            }

            String newTaskDueDate;
            if (taskDueDate.isEmpty()) {
                newTaskDueDate = null;
            } else if (taskDueDate.equals("Invalid")) {
                newTaskDueDate = "Invalid";
            } else {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                Date date = dateFormat.parse(taskDueDate);
                dateFormat.applyPattern("dd/MM/yyyy");
                newTaskDueDate = dateFormat.format(date);
            }

            taskService.editTask(task, taskName, taskDescription, newTaskDueDate);

            if (selectedRooms != null && !selectedRooms.isEmpty()) {
                String roomsDecoded = StringEscapeUtils.unescapeHtml4(selectedRooms); //ChatGpt code
                String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
                List<String> taskRoomNamesList = Arrays.stream(roomsString.split("`"))
                        .filter(room -> !room.isBlank())
                        .toList();

                taskService.editTaskRooms(record, task, taskRoomNamesList);
            }

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException | ParseException e) {
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoName", renoName);
            model.addAttribute("taskId", taskId);
            model.addAttribute("taskName", task.getName());
            model.addAttribute("newTaskName", taskName);
            model.addAttribute("taskDescription", taskDescription);
            model.addAttribute("descriptionLength", taskDescription.length() + "/512");
            model.addAttribute("taskDueDate", taskDueDate);
            model.addAttribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]");
            model.addAttribute("taskRooms", selectedRooms);
            model.addAttribute("mode", "edit");

            List<String> errorMessages = taskService.getErrorMessages(e.getMessage());
            model.addAttribute("newTaskNameErrorMessage", errorMessages.get(0));
            model.addAttribute("taskDescriptionErrorMessage", errorMessages.get(1));
            model.addAttribute("dueDateErrorMessage", errorMessages.get(2));

            return "taskFormTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }
}