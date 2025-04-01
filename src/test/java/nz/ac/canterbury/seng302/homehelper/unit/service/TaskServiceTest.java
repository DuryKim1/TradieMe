package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;

@Import(TaskService.class)
public class TaskServiceTest {


    @Test
    public void addTaskTest_WithDueDate() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(taskRepositorySpy).save(Mockito.any(Task.class));

        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        taskService.addTask(new Task("Task 1", "First task", "01/01/3025"));

        ArgumentCaptor<Task> formResultCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepositorySpy).save(formResultCaptor.capture());

        Task capturedTask = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedTask);
        Assertions.assertEquals("Task 1", capturedTask.getName());
        Assertions.assertEquals("First task", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
    }

    @Test
    public void addTaskTest_WithoutDueDate() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(taskRepositorySpy).save(Mockito.any(Task.class));

        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        taskService.addTask(new Task("Task 2", "Second task", null));

        ArgumentCaptor<Task> formResultCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepositorySpy).save(formResultCaptor.capture());

        Task capturedTask = formResultCaptor.getValue();
        Assertions.assertNotNull(capturedTask);
        Assertions.assertEquals("Task 2", capturedTask.getName());
        Assertions.assertEquals("Second task", capturedTask.getDescription());
        Assertions.assertNull(capturedTask.getDueDate());
    }

    static Stream<Arguments> invalidFormInputs() {
        return Stream.of(
                Arguments.of("", "First task", "01/01/3025"),
                Arguments.of(null, "First task", "01/01/3025"),
                Arguments.of("Task !", "First task", "01/01/3025"),
                Arguments.of("Task 1", "", "01/01/3025"),
                Arguments.of("Task 1", "First task".repeat(1000), "01/01/3025"),
                Arguments.of("Task 1", null, "01/01/3025"),
                Arguments.of("Task 1", "First task", "01/01/2025")
        );
    }
    @ParameterizedTest
    @MethodSource("invalidFormInputs")
    public void addTaskTest_invalidInputs(String name, String description, String dueDate) {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                taskService.validateTask(new Task(name , description , dueDate)));

        Mockito.verify(taskRepositorySpy, never()).findAll();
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
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(1, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_OneTaskPerPage_MoreTasksThanFullPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        taskService.setNumberOfTasks(1);
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(4, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_NoTasks() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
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
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 11;
        List<Integer> expectedPages = Arrays.asList(1, 9, 10, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));


    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_FirstPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 1;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_TwoFromFirstPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 3;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4, 5, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_TwoFromFinalPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 9;
        List<Integer> expectedPages = Arrays.asList(1, 7, 8, 9, 10, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_GreaterThan10_MiddlePage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordMoreThanTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 6;
        List<Integer> expectedPages = Arrays.asList(1, 4, 5, 6, 7, 8, 11);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_10Pages() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecordTenTasks();
        taskService.setNumberOfTasks(1);
        int currentPage = 9;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void getVisiblePaginationPages_LessThan10Pages() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecord();
        taskService.setNumberOfTasks(1);
        int currentPage = 2;
        List<Integer> expectedPages = Arrays.asList(1, 2, 3, 4);

        Assertions.assertEquals(expectedPages, taskService.getPageList(currentPage, renovationRecord));
    }

    @Test
    public void editIcon_null_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), null);

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidPaintRoller_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-paint-roller");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidHammer_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-hammer");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidFaucet_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-faucet");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidBroom_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-broom");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidBolt_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-bolt");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_ValidHouseDamage_IsAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-house-damage");

        verify(taskRepositorySpy, times(2)).save(task); // task has been updated

    }

    @Test
    public void editIcon_InvalidImage_NotAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "images/DefaultProfileImage.png");

        verify(taskRepositorySpy, times(1)).save(task); // task has been updated

    }

    @Test
    public void editIcon_InvalidEmptyString_NotAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "");

        verify(taskRepositorySpy, times(1)).save(task); // task has been updated

    }

    @Test
    public void editIcon_InvalidHammerAndExtra_NotAddedToRepository() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        RoomRepository roomRepositorySpy = Mockito.mock(RoomRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy, roomRepositorySpy);

        Task task = Mockito.mock(Task.class);
        when(taskRepositorySpy.findById(any())).thenReturn(Optional.of(task));

        taskService.addTask(task);

        verify(taskRepositorySpy, times(1)).save(task); // task has added

        taskService.editIcon(task.getId(), "fa-solid fa-hammerfa-solid fa-hammer");

        verify(taskRepositorySpy, times(1)).save(task); // task has been updated

    }



}
