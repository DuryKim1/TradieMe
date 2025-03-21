package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Service class for Tasks
 * This class links automatically with @link{TaskRepository}
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private Integer numberOfTasks = 10;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Validates task name and description before being stored
     * @param task task being validated and stored
     * @return the saved Task
     */
    public Task addTask(Task task) throws IllegalArgumentException {
        return taskRepository.save(task);
    }

    /**
     * Validates the name, description and due date of a task
     * @param task the task being validated
     */
    public void validateTask(Task task) throws IllegalArgumentException, ParseException {
        int maxTaskNameLength = 255;
        if (task.getName() == null || task.getName().isEmpty() || containsNonAlphaNumeric(task.getName())) {
            throw new IllegalArgumentException("Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        } else if (task.getName().length() > maxTaskNameLength) {
            throw new IllegalArgumentException("Task name must be 255 characters or less");
        }

        int maxTaskDescriptionLength = 512;
        if (task.getDescription() == null || task.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Task description cannot be empty");
        } else if (task.getDescription().length() > maxTaskDescriptionLength) {
            throw new IllegalArgumentException("Task description must be 512 characters or less");
        }

        if (task.getDueDate() != null){
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            Date taskDate = dateFormat.parse(task.getDueDate());
            String todayDateString = dateFormat.format(new Date());
            Date todayDate = dateFormat.parse(todayDateString);
            if (taskDate.before(todayDate)) {
                throw new IllegalArgumentException("Due date must be in the future");
            }
        }
    }

    /**
     * Checks if a name contains non-alphanumeric characters excluding spaces, dots, hyphens and apostrophes
     * @param name string being checked
     * @return boolean indicating if name has non-alphanumeric characters
     */
    public boolean containsNonAlphaNumeric(String name) {
        Pattern p = Pattern.compile("[^\\p{L}\\p{N} .,'-]"); //ChatGPT used to find how to make regular expression
        return p.matcher(name).find();
    }

    public void setNumberOfTasks(Integer numberOfTasks) {
        this.numberOfTasks = numberOfTasks;
    }

    public Pageable getTasks(Integer page) {
        return PageRequest.of(page, 10);
    }

    public Slice<Task> getTaskPages (Pageable pageRequest, RenovationRecord renovationRecord) {
        return taskRepository.findAllFromRenovationRecord(renovationRecord, pageRequest);
    }


}
