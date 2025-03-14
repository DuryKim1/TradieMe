package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }


    public Task addTask(Task task) throws IllegalArgumentException {
        if (task.getName() == null || task.getName().isEmpty()) {
            throw new IllegalArgumentException("Task name cannot be null or empty");
        }
        if (task.getDescription() == null || task.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Task description cannot be null or empty");
        }
        return taskRepository.save(task);
    }

    public void validateTask(Task task) throws IllegalArgumentException, ParseException {
        if (task.getName() == null || task.getName().isEmpty() || containsNonAlphaNumeric(task.getName())) {
            throw new IllegalArgumentException("Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        }

        if (task.getDescription() == null || task.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Task description cannot be empty");
        } else if (task.getDescription().length() > 512) {
            throw new IllegalArgumentException("Task description must be 512 characters or less");
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        Date taskDate = dateFormat.parse(task.getDueDate());
        String todayDateString = dateFormat.format(new Date());
        Date todayDate = dateFormat.parse(todayDateString);
        if (taskDate.before(todayDate)) {
            throw new IllegalArgumentException("Due date must be in the future");
        }
    }

    public boolean containsNonAlphaNumeric(String name) {
        Pattern p = Pattern.compile("[^\\p{L}\\p{N} .,'-]"); //ChatGPT used to find how to make regular expression
        return p.matcher(name).find();
    }
}
