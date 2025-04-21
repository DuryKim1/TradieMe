package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {
    @Mock
    public TaskRepository taskRepository;
    @Mock
    public RoomRepository roomRepository;
    @Mock
    public ValidationService validationService;
    @InjectMocks
    public TaskService taskService;

    @Test
    public void addTaskTest_WithDueDate() {
        Mockito.doAnswer(invocation -> invocation.getArgument(0))
                .when(taskRepository)
                .save(Mockito.any(Task.class));

        taskService.addTask(new Task("Task 1", "First task", "01/01/3025"));

        ArgumentCaptor<Task> formResultCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(formResultCaptor.capture());

        Task capturedTask = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedTask);
        Assertions.assertEquals("Task 1", capturedTask.getName());
        Assertions.assertEquals("First task", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
    }

    @Test
    public void addTaskTest_WithoutDueDate() {
        Mockito.doAnswer(invocation -> invocation.getArgument(0))
                .when(taskRepository)
                .save(Mockito.any(Task.class));

        taskService.addTask(new Task("Task 2", "Second task", null));

        ArgumentCaptor<Task> formResultCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(formResultCaptor.capture());

        Task capturedTask = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedTask);
        Assertions.assertEquals("Task 2", capturedTask.getName());
        Assertions.assertEquals("Second task", capturedTask.getDescription());
        Assertions.assertNull(capturedTask.getDueDate());
    }

    static Stream<Arguments> expectedErrorMessages() {
        return Stream.of(
                Arguments.of(TaskService.TASK_NAME_EMPTY_OR_INVALID,
                        TaskService.TASK_NAME_EMPTY_OR_INVALID, "", ""),
                Arguments.of(TaskService.TASK_NAME_EMPTY_OR_INVALID +
                                TaskService.TASK_NAME_OVER_255_CHARS,
                        TaskService.TASK_NAME_OVER_255_CHARS, "", ""),
                Arguments.of(TaskService.TASK_NAME_OVER_255_CHARS +
                                TaskService.TASK_DESCRIPTION_EMPTY,
                        TaskService.TASK_NAME_OVER_255_CHARS, TaskService.TASK_DESCRIPTION_EMPTY, ""),
                Arguments.of(TaskService.TASK_NAME_OVER_255_CHARS +
                                TaskService.TASK_DESCRIPTION_EMPTY +
                                TaskService.TASK_DESCRIPTION_OVER_512_CHARS,
                        TaskService.TASK_NAME_OVER_255_CHARS, TaskService.TASK_DESCRIPTION_OVER_512_CHARS, ""),
                Arguments.of(TaskService.TASK_NAME_OVER_255_CHARS +
                                TaskService.TASK_DESCRIPTION_OVER_512_CHARS +
                                TaskService.TASK_DUE_DATE_INVALID_FORMAT,
                        TaskService.TASK_NAME_OVER_255_CHARS, TaskService.TASK_DESCRIPTION_OVER_512_CHARS,
                        TaskService.TASK_DUE_DATE_INVALID_FORMAT),
                Arguments.of(TaskService.TASK_NAME_OVER_255_CHARS +
                                TaskService.TASK_DESCRIPTION_OVER_512_CHARS +
                                TaskService.TASK_DUE_DATE_INVALID_FORMAT +
                                TaskService.TASK_DUE_DATE_NOT_IN_FUTURE,
                        TaskService.TASK_NAME_OVER_255_CHARS, TaskService.TASK_DESCRIPTION_OVER_512_CHARS,
                        TaskService.TASK_DUE_DATE_NOT_IN_FUTURE),
                Arguments.of(TaskService.TASK_NAME_OVER_255_CHARS +
                                TaskService.TASK_DESCRIPTION_OVER_512_CHARS +
                                TaskService.TASK_DUE_DATE_INVALID_FORMAT +
                                TaskService.TASK_DUE_DATE_NOT_IN_FUTURE +
                                TaskService.TASK_DUE_DATE_INVALID_DATE,
                        TaskService.TASK_NAME_OVER_255_CHARS, TaskService.TASK_DESCRIPTION_OVER_512_CHARS,
                        TaskService.TASK_DUE_DATE_INVALID_DATE)
        );
    }
    @ParameterizedTest
    @MethodSource("expectedErrorMessages")
    public void getErrorMessages_AllErrorMessagesStringProvided_CorrectSeparateErrorMessagesReturned
            (String allErrorMessages, String taskNameErrorMessage, String taskDescriptionErrorMessage,
             String taskDueDateErrorMessage) {

        List<String> errorMessages = taskService.getErrorMessages(allErrorMessages);

        Assertions.assertEquals(taskNameErrorMessage, errorMessages.get(0));
        Assertions.assertEquals(taskDescriptionErrorMessage, errorMessages.get(1));
        Assertions.assertEquals(taskDueDateErrorMessage, errorMessages.get(2));
    }

    private RenovationRecord establishRenovationRecord() {
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList(new Room("room"), new Room("secondRoom")), "test@email.com");
        Task task = new Task("Test", "Test", "05/10/2049");
        Task task2 = new Task("secondTest", "Test", "05/10/2049");
        Task task3 = new Task("thirdTest", "Test", "05/10/2049");
        Task task4 = new Task("fourthTest", "Test", "05/10/2049");
        renovationRecord.setTasks(Arrays.asList(task, task2, task3, task4));

        return renovationRecord;
    }
    @Test
    public void getNumberOfTaskPages_DefaultTaskAmount_LessTasksThanFullPage() {
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(1, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_OneTaskPerPage_MoreTasksThanFullPage() {
        taskService.setNumberOfTasks(1);
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(4, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_NoTasks() {
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList(new Room("room"), new Room("secondRoom")), "test@email.com");

        Assertions.assertEquals(0, taskService.getNumPages(renovationRecord));
    }

    private RenovationRecord establishRenovationRecordMoreThanTenTasks() {
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList(new Room("room"), new Room("secondRoom")), "test@email.com");
        Task task = new Task("Test", "Test", "05/10/2049");
        Task task2 = new Task("secondTest", "Test", "05/10/2049");
        Task task3 = new Task("thirdTest", "Test", "05/10/2049");
        Task task4 = new Task("fourthTest", "Test", "05/10/2049");
        Task task5 = new Task("fifthTest", "Test", "05/10/2049");
        Task task6 = new Task("sixthTest", "Test", "05/10/2049");
        Task task7 = new Task("seventhTest", "Test", "05/10/2049");
        Task task8 = new Task("eighthTest", "Test", "05/10/2049");
        Task task9 = new Task("ninthTest", "Test", "05/10/2049");
        Task task10 = new Task("tenthTest", "Test", "05/10/2049");
        Task task11 = new Task("eleventhTest", "Test", "05/10/2049");
        renovationRecord.setTasks(Arrays.asList(task, task2, task3, task4, task5, task6, task7, task8, task9, task10, task11));

        return renovationRecord;
    }

    private RenovationRecord establishRenovationRecordTenTasks() {
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList(new Room("room"), new Room("secondRoom")), "test@email.com");
        Task task = new Task("Test", "Test", "05/10/2049");
        Task task2 = new Task("secondTest", "Test", "05/10/2049");
        Task task3 = new Task("thirdTest", "Test", "05/10/2049");
        Task task4 = new Task("fourthTest", "Test", "05/10/2049");
        Task task5 = new Task("fifthTest", "Test", "05/10/2049");
        Task task6 = new Task("sixthTest", "Test", "05/10/2049");
        Task task7 = new Task("seventhTest", "Test", "05/10/2049");
        Task task8 = new Task("eighthTest", "Test", "05/10/2049");
        Task task9 = new Task("ninthTest", "Test", "05/10/2049");
        Task task10 = new Task("tenthTest", "Test", "05/10/2049");
        renovationRecord.setTasks(Arrays.asList(task, task2, task3, task4, task5, task6, task7, task8, task9, task10));

        return renovationRecord;
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_FinalPage() {
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 11;
        List<Integer> expectedPages = Arrays.asList(1, 9, 10, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_FirstPage() {
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 1;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_TwoFromFirstPage() {
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 3;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4, 5, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_TwoFromFinalPage() {
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 9;
        List<Integer> expectedPages = Arrays.asList(1, 7, 8, 9, 10, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_MiddlePage() {
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 6;
        List<Integer> expectedPages = Arrays.asList(1, 4, 5, 6, 7, 8, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_10Pages() {
        RenovationRecord renovationRecord = establishRenovationRecordTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 9;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_LessThan10Pages() {
        RenovationRecord renovationRecord = establishRenovationRecord();
        taskService.setNumberOfTasks(1);
        int currentPage = 2;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void editIcon_null_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), null);

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidPaintRoller_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-paint-roller");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidHammer_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-hammer");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidFaucet_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-faucet");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidBroom_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-broom");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidBolt_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-bolt");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_ValidHouseDamage_IsAddedToRepository() {
        Task task = Mockito.mock(Task.class);
        when(taskRepository.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-house-damage");

        verify(taskRepository, times(2)).save(task); // task has been updated
    }

    @Test
    public void editIcon_InvalidImage_NotAddedToRepository() {
        Task task = Mockito.mock(Task.class);

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task);

        taskService.editIcon(task.getId(), "images/DefaultProfileImage.png");

        verify(taskRepository, times(1)).save(task);
    }

    @Test
    public void editIcon_InvalidEmptyString_NotAddedToRepository() {
        Task task = Mockito.mock(Task.class);

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task);

        taskService.editIcon(task.getId(), "");

        verify(taskRepository, times(1)).save(task);
    }

    @Test
    public void editIcon_InvalidHammerAndExtra_NotAddedToRepository() {
        Task task = Mockito.mock(Task.class);

        taskService.addTask(task);

        verify(taskRepository, times(1)).save(task);

        taskService.editIcon(task.getId(), "fa-solid fa-hammerfa-solid fa-hammer");

        verify(taskRepository, times(1)).save(task);
    }
}
