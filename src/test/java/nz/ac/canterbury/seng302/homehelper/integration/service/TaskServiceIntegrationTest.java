package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.stream.Stream;

import static org.mockito.Mockito.never;

@SpringBootTest
public class TaskServiceIntegrationTest {
    @MockBean
    private TaskRepository taskRepository;
    @MockBean
    private RoomRepository roomRepository;
    @Autowired
    private ValidationService validationService;
    @Autowired
    private TaskService taskService;

    static Stream<Arguments> validTaskDetails() {
        return Stream.of(
                Arguments.of("Task 1", "First task", "01/01/3025"),
                Arguments.of("Task 1", "First task", ""),
                Arguments.of("Task 1", "First task", null),
                Arguments.of("A", "First task", "01/01/3025"),
                Arguments.of("A".repeat(255), "First task", "01/01/3025"),
                Arguments.of("Task .", "First task", "01/01/3025"),
                Arguments.of("Task -", "First task", "01/01/3025"),
                Arguments.of("Task '", "First task", "01/01/3025"),
                Arguments.of("Task 1", "A", "01/01/3025"),
                Arguments.of("Task 1", "A".repeat(512), "01/01/3025"),
                Arguments.of("Task 1", "First task", "31/12/3025"),
                Arguments.of("Task 1", "First task", "28/02/3025")
        );
    }
    @ParameterizedTest
    @MethodSource("validTaskDetails")
    public void validateTask_invalidTaskDetails_ExceptionNotThrown(String name, String description, String dueDate) {
        Assertions.assertDoesNotThrow(() ->
                taskService.validateTask(new Task(name, description, dueDate)));
    }

    static Stream<Arguments> invalidTaskDetails() {
        return Stream.of(
                Arguments.of("", "First task", "01/01/3025"),
                Arguments.of(null, "First task", "01/01/3025"),
                Arguments.of("A".repeat(256), "First task", "01/01/3025"),
                Arguments.of("Task !", "First task", "01/01/3025"),
                Arguments.of("Task 1", "", "01/01/3025"),
                Arguments.of("Task 1", null, "01/01/3025"),
                Arguments.of("Task 1", "A".repeat(513), "01/01/3025"),
                Arguments.of("Task 1", "First task", "01/01/2025"),
                Arguments.of("Task 1", "First task", "1/1/3025"),
                Arguments.of("Task 1", "First task", "3025/01/01"),
                Arguments.of("Task 1", "First task", "01-01-3025"),
                Arguments.of("Task 1", "First task", "29/02/3025")
        );
    }
    @ParameterizedTest
    @MethodSource("invalidTaskDetails")
    public void validateTask_invalidTaskDetails_ExceptionThrown(String name, String description, String dueDate) {
        Assertions.assertThrows(IllegalArgumentException.class, () ->
                taskService.validateTask(new Task(name , description , dueDate)));

        Mockito.verify(taskRepository, never()).findAll();
    }
}
