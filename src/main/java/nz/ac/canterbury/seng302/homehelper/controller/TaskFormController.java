package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TaskFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final TaskService taskService;

    @Autowired
    public TaskFormController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/create-task")
    public String getTemplate() {
        logger.info("GET /create-task");
        return "taskForm";
    }
}
