package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Service class for Tasks
 * This class links automatically with @link{TaskRepository}
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final RoomRepository roomRepository;
    private final ValidationService validationService;

    private Integer numberOfTasks = 5;

    public static final String TASK_NAME_EMPTY_OR_INVALID = "Task name cannot be empty and must only include " +
            "letters, numbers, spaces, dots, hyphens or apostrophes";
    public static final String TASK_NAME_OVER_255_CHARS = "Task name must be 255 characters or less";
    public static final String TASK_DESCRIPTION_EMPTY = "Task description cannot be empty";
    public static final String TASK_DESCRIPTION_OVER_512_CHARS = "Task description must be 512 characters or less";
    public static final String TASK_DUE_DATE_INVALID_FORMAT = "Date is not in valid format, DD/MM/YYYY";
    public static final String TASK_DUE_DATE_NOT_IN_FUTURE = "Due date must be in the future";
    public static final String TASK_DUE_DATE_INVALID_DATE = "Due date is not a valid date";

    @Autowired
    public TaskService(TaskRepository taskRepository, RoomRepository roomRepository, ValidationService validationService) {
        this.taskRepository = taskRepository;
        this.roomRepository = roomRepository;
        this.validationService = validationService;
    }

    /**
     * Gets a task by its unique ID number
     * @param id ID number of the task
     * @return Task with the unique ID number
     */
    public Task getTaskById(long id) {
        return taskRepository.findById(id).orElse(null);
    }

    /**
     * Gets a task and validates if it belongs to a renovation record
     * @param name name of the task
     * @param id ID of the task
     * @param record renovation record the task should belong to
     * @return The task if it exists and belongs to the renovation record, otherwise null is returned
     */
    public Task getAndAuthenticateTask(String name, long id, RenovationRecord record) {
        Task task = getTaskById(id);
        task = (task != null && Objects.equals(task.getName(), name) && task.getRenovationRecord() == record) ? task : null;
        return task;
    }

    /**
     * Gets all tasks in database storage
     * @return All tasks currently saved in storage
     */
    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    /**
     * Sets empty task due date to null before storing task
     * @param task task being stored
     */
    public void addTask(Task task) throws IllegalArgumentException {
        if (validationService.stringEmpty(task.getDueDate())) {
            task.setDueDate(null);
        }
        taskRepository.save(task);
    }

    /**
     * Adds renovation record rooms to a task if the room names are in the list of selected task rooms
     * @param record renovation record the rooms belong to
     * @param task new task which rooms will be added to
     * @param taskRoomNames list of record room names which will be added to the task
     */
    public void addTaskRooms(RenovationRecord record, Task task, List<String> taskRoomNames) {
        for (String roomName : taskRoomNames) {
            for (Room room : record.getRooms()) {
                if (room.getName().equals(roomName)) {
                    room.addTask(task);
                    task.addRoom(room);
                }
            }
        }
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
        if (validationService.stringEmpty(newDueDate)) {
            task.setDueDate(null);
        } else {
            task.setDueDate(newDueDate);
        }
        taskRepository.save(task);
    }

    /**
     * Changes the icon of the given task. null values for icon are allowed here as
     * they mean that the user has not chosen an icon yet.
     * @param taskId the id of the {@link Task} entity that needs its icon changed.
     * @param icon This is a string that represents a html class item for an icon.
     */
    public void editIcon(long taskId, String icon) {
        if (icon == null || RenovationDetailsController.ICON_LIST.contains(icon)) {
            Task task = taskRepository.findById(taskId).isPresent() ? taskRepository.findById(taskId).get():null;
            if (task != null) {
                task.setIcon(icon);
                taskRepository.save(task);
            }
        }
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
            task.removeRoom(room);
            room.removeTask(task);
            roomRepository.save(room);
        }
        for (String roomName : roomNames) {
            for (Room room : renovationRecord.getRooms()) {
                if (room.getName().equals(roomName)) {
                    room.addTask(task);
                    task.addRoom(room);
                    roomRepository.save(room);
                }
            }
        }
    }

    /**
     * Validates the name, description and due date of a task
     * @param task the task being validated
     */
    public void validateTask(Task task) throws IllegalArgumentException, ParseException {
        List<String> errors = new ArrayList<>();

        int maxTaskNameLength = 255;
        if (validationService.stringEmpty(task.getName()) ||
                validationService.containsNonAlphaNumeric(task.getName())) {
            errors.add(TASK_NAME_EMPTY_OR_INVALID);
        } else if (task.getName().length() > maxTaskNameLength) {
            errors.add(TASK_NAME_OVER_255_CHARS);
        }

        if (validationService.stringEmpty(task.getDescription())) {
            errors.add(TASK_DESCRIPTION_EMPTY);
        } else if (!validationService.correctDescriptionLength(task.getDescription())) {
            errors.add(TASK_DESCRIPTION_OVER_512_CHARS);
        }

        if (!validationService.stringEmpty(task.getDueDate())) {
            if (!Pattern.matches("[0-9]{2}/[0-9]{2}/[0-9]{4}", task.getDueDate())) {
                errors.add(TASK_DUE_DATE_INVALID_FORMAT);
            } else {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                    dateFormat.setLenient(false);
                    Date taskDate = dateFormat.parse(task.getDueDate());
                    String todayDateString = dateFormat.format(new Date());
                    Date todayDate = dateFormat.parse(todayDateString);
                    if (taskDate.before(todayDate)) {
                        errors.add(TASK_DUE_DATE_NOT_IN_FUTURE);
                    }
                } catch (ParseException e) {
                    errors.add(TASK_DUE_DATE_INVALID_DATE);
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
    }

    /**
     * Goes through a string of all detected errors from the add task or edit task form
     * and assigns an error message from the string to be displayed for each
     * field of the form
     * @param allErrorMessages String of all errors detected from the add task or edit task form
     * @return List of error messages (one for each input field of the form) that will
     * be displayed on the form
     */
    public List<String> getErrorMessages(String allErrorMessages) {
        String newTaskNameErrorMessage = "";
        if (allErrorMessages.contains(TASK_NAME_EMPTY_OR_INVALID)) {
            newTaskNameErrorMessage = TASK_NAME_EMPTY_OR_INVALID;
        }
        if (allErrorMessages.contains(TASK_NAME_OVER_255_CHARS)) {
            newTaskNameErrorMessage = TASK_NAME_OVER_255_CHARS;
        }

        String taskDescriptionErrorMessage = "";
        if (allErrorMessages.contains(TASK_DESCRIPTION_EMPTY)) {
            taskDescriptionErrorMessage = TASK_DESCRIPTION_EMPTY;
        }
        if (allErrorMessages.contains(TASK_DESCRIPTION_OVER_512_CHARS)) {
            taskDescriptionErrorMessage = TASK_DESCRIPTION_OVER_512_CHARS;
        }

        String taskDueDateErrorMessage = "";
        if (allErrorMessages.contains(TASK_DUE_DATE_INVALID_FORMAT)) {
            taskDueDateErrorMessage = TASK_DUE_DATE_INVALID_FORMAT;
        }
        if (allErrorMessages.contains(TASK_DUE_DATE_NOT_IN_FUTURE)) {
            taskDueDateErrorMessage = TASK_DUE_DATE_NOT_IN_FUTURE;
        }
        if (allErrorMessages.contains(TASK_DUE_DATE_INVALID_DATE)) {
            taskDueDateErrorMessage = TASK_DUE_DATE_INVALID_DATE;
        }

        return List.of(newTaskNameErrorMessage, taskDescriptionErrorMessage, taskDueDateErrorMessage);
    }

    /**
     * Sets the number of tasks to show in one page.
     * This value is then used in the getNumPages and getTaskPages methods and when
     * finding the number of pages and calling the taskRepository to get a Slice object for the tasks.
     * -> User selected task amount is not yet implemented.
     *
     * @param numberOfTasks The number of tasks to be displayed on a single page.
     */
    public void setNumberOfTasks(Integer numberOfTasks) {
        this.numberOfTasks = numberOfTasks;
    }

    /**
     * Gets the total number of pages of tasks when paginating by the set numberOfTasks
     * Uses Math.ceil to round up the result so that the remaining tasks have a page.
     * @param record The RenovationRecord for which the tasks are being paginated.
     * @return The total number of pages to be displayed.
     */
    public int getNumPages(RenovationRecord record) {
        if (numberOfTasks == 0 || record.getTasks() == null || record.getTasks().isEmpty()) {
            return 0;
        }
        return (int)Math.ceil((double) (record.getTasks().size()) / numberOfTasks);
    }

    /**
     * Gets the Slice batch object of Tasks on the given page.
     * Uses the set numberOfTasks to determine the number of tasks to be included in the Slice.
     * @param page The page number to select. (Offset for the database query.)
     * @param renovationRecord The RenovationRecord for the tasks to be selected.
     * @return The Slice object containing the batch of tasks.
     */
    public Slice<Task> getTaskPages(Integer page, RenovationRecord renovationRecord) {
        Integer userInputDifference = 1;
        Pageable pageRequest  = PageRequest.of(page - userInputDifference, numberOfTasks);
        return taskRepository.findAllFromRenovationRecord(renovationRecord, pageRequest);
    }


    /**
     * Gets a list of the pages to be displayed for task pagination.
     * If the list is more than 10 then it gets the 4 pages surrounding the current page and the final and first page and returns
     * the list as distinct elements that are filtered to be between the final and 0.
     * Makes the check and creates different lists in order to match the AC3 of UserStory 15
     * Used by the RenovationDetailsController
     * @param currentPage the currently active page to base the others off of.
     * @param renovationRecord the record for which the tasks are from.
     * @return A list of the visible pagination button pages.
     */
    public List<Integer> getPageList(Integer currentPage, RenovationRecord renovationRecord) {
        int numPages = getNumPages(renovationRecord);
        if (numPages > 10) {
            return Stream.of(1, currentPage - 2, currentPage - 1, currentPage, currentPage + 1, currentPage + 2, numPages)
                    .filter(num -> num > 0 && num <= numPages).distinct().toList();
        } else {
            return IntStream.range(1, (numPages+1)).boxed().toList();
        }
    }

    /**
     * Checks if a page number falls inside the page numbers for a list of tasks
     * @param pageList list of page numbers
     * @param pageNumber page number being validation
     * @return true if page number in page list, false otherwise
     */
    public Boolean pageNumberIsInTaskPageList(List<Integer> pageList, Integer pageNumber) {
        return validationService.pageNumberIsInPageList(pageList, pageNumber);
    }
}
