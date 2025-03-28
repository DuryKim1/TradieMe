package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service class for Tasks
 * This class links automatically with @link{TaskRepository}
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final RoomRepository roomRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository, RoomRepository roomRepository) {
        this.taskRepository = taskRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Gets all tasks in database storage
     * @return All tasks currently saved in storage
     */
    public List<Task> getTasks() {
        return taskRepository.findAll();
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
     * Validates the new name, description and due date entered into the edit task form
     * If all values are correct, then task is saved with new values
     * Otherwise, throws an exception and displays all failed validations
     * @param task task that is being edited
     * @param newName new name to either be rejected or saved
     * @param newDescription new description to either be rejected or saved
     * @param newDueDate new due date to either be rejected or saved
     */
    public void editTask(Task task, String newName, String newDescription, String newDueDate) throws IllegalArgumentException, ParseException {
        validateTask(new Task(newName, newDescription, newDueDate));
        task.setName(newName);
        task.setDescription(newDescription);
        task.setDueDate(newDueDate);
        taskRepository.save(task);
    }

    /**
     * Looks through the room names entered into the edit task form to determine
     * which will be removed from the task rooms and which will be added to the task rooms
     * @param renovationRecord renovation record where all rooms belong to
     * @param task task that is being edited
     * @param roomNames list of room names that the task will be updated to have
     */
    public void editTaskRooms(RenovationRecord renovationRecord, Task task, List<String> roomNames) {
        List<Room> roomsToRemove = new ArrayList<>();
        for (Room room : task.getRooms()) {
            if (!roomNames.contains(room.getName())) {
                roomsToRemove.add(room);
            }
        }
        for (Room room : roomsToRemove) {
            task.getRooms().remove(room);
            roomRepository.save(room);
        }
        for (String roomName : roomNames) {
            for (Room room : renovationRecord.getRooms()) {
                if (room.getName().equals(roomName)) {
                    room.setTask(task);
                    roomRepository.save(room);
                    task.getRooms().add(room);
                }
            }
        }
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

}
