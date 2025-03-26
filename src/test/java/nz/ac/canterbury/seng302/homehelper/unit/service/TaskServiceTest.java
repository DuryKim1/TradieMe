package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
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
import java.util.stream.Stream;

import static org.mockito.Mockito.never;

@Import(TaskService.class)
public class TaskServiceTest {
    @Test
    public void addTaskTest_WithDueDate() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(taskRepositorySpy).save(Mockito.any(Task.class));

        TaskService taskService = new TaskService(taskRepositorySpy);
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
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(taskRepositorySpy).save(Mockito.any(Task.class));

        TaskService taskService = new TaskService(taskRepositorySpy);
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
        TaskService taskService = new TaskService(taskRepositorySpy);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                taskService.validateTask(new Task(name , description , dueDate)));

        Mockito.verify(taskRepositorySpy, never()).findAll();
    }

    private RenovationRecord establishRenovationRecord() {
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList("room", "secondRoom"));
        Task task = new Task("Test", "Test", "05/10/2049");
        Task task2 = new Task("secondTest", "Test", "05/10/2049");
        Task task3 = new Task("thirdTest", "Test", "05/10/2049");
        Task task4 = new Task("fourthTest", "Test", "05/10/2049");
        Task task5 = new Task("fifthTest", "Test", "05/10/2049");
        renovationRecord.setTasks(Arrays.asList(task, task2, task3, task4, task5));

        return renovationRecord;
    }
    @Test
    public void getNumberOfTaskPages_DefaultTaskAmount_LessTasksThanFullPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy);
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(1, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_OneTaskPerPage_MoreTasksThanFullPage() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy);
        taskService.setNumberOfTasks(1);
        RenovationRecord renovationRecord = establishRenovationRecord();

        Assertions.assertEquals(5, taskService.getNumPages(renovationRecord));
    }

    @Test
    public void getNumberOfTaskPages_NoTasks() {
        TaskRepository taskRepositorySpy = Mockito.mock(TaskRepository.class);
        TaskService taskService = new TaskService(taskRepositorySpy);
        RenovationRecord renovationRecord = new RenovationRecord("Test", "Test", Arrays.asList("room", "secondRoom"));

        Assertions.assertEquals(0, taskService.getNumPages(renovationRecord));
    }


}
