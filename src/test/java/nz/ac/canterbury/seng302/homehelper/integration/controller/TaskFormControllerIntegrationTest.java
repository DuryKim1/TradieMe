package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.TaskFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
public class TaskFormControllerIntegrationTest {
    @Autowired
    private TaskFormController taskFormController;
    private MockMvc mockMvc;
    @Autowired
    private TaskService taskService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private TaskRepository taskRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @MockBean
    private RoomRepository roomRepository;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskFormController).build();
    }

    @Test
    void testGetTaskForm() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("renoName", record.getName()))
                .andExpect(model().attribute("renoId", record.getId()))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("descriptionLength", "0/512"));
    }

    @Test
    void testGetTaskForm_RecordNotFound() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", "Renovation")
                        .param("id", Long.toString(2L))
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    void testPostTaskForm_RecordNotFound() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(2L))
                        .param("newTaskName", "Task 1")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    void testPostTaskForm_validInputWithoutRooms_callsTaskRepository() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation",
                new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task 1")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name="
                        + record.getName()
                        + "&id=" + record.getId()
                        + "&search=false"));

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(taskCaptor.capture());
        Task capturedTask = taskCaptor.getValue();
        Assertions.assertEquals("Task 1", capturedTask.getName());
        Assertions.assertEquals("Task 1 Description", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
    }

    @Test
    void testPostTaskForm_validInputWithRooms_callsTaskRepository() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        List<Room> testRooms = List.of(new Room("Kitchen"), new Room("Bathroom"), new Room("Laundry"));
        record.setRooms(testRooms);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task 1")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "Kitchen`Laundry")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name="
                        + record.getName()
                        + "&id=" + record.getId()
                        + "&search=false"));

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(taskCaptor.capture());
        Task capturedTask = taskCaptor.getValue();
        Assertions.assertEquals("Task 1", capturedTask.getName());
        Assertions.assertEquals("Task 1 Description", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
        Assertions.assertEquals(List.of("Kitchen", "Laundry"), capturedTask.getRooms().stream().map(Room::getName).toList());
    }

    static Stream<Arguments> invalidNames() {
        return Stream.of(
                Arguments.of("", TaskService.TASK_NAME_EMPTY_OR_INVALID),
                Arguments.of("Task !", TaskService.TASK_NAME_EMPTY_OR_INVALID),
                Arguments.of("Task #", TaskService.TASK_NAME_EMPTY_OR_INVALID),
                Arguments.of("Task ()", TaskService.TASK_NAME_EMPTY_OR_INVALID),
                Arguments.of("Task :", TaskService.TASK_NAME_EMPTY_OR_INVALID),
                Arguments.of("A".repeat(256), TaskService.TASK_NAME_OVER_255_CHARS)
        );
    }
    @ParameterizedTest
    @MethodSource("invalidNames")
    void testPostTaskForm_invalidInputName_invalidNameMessage(String invalidName, String expectedErrorMessage)
            throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation",
                new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", invalidName)
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("newTaskNameErrorMessage", expectedErrorMessage));
    }

    static Stream<Arguments> invalidDescriptions() {
        return Stream.of(
                Arguments.of("", TaskService.TASK_DESCRIPTION_EMPTY),
                Arguments.of("A".repeat(513), TaskService.TASK_DESCRIPTION_OVER_512_CHARS)
        );
    }
    @ParameterizedTest
    @MethodSource("invalidDescriptions")
    void testPostTaskForm_invalidInputDescriptionBlank_invalidDescriptionMessage(
            String invalidDescription, String expectedErrorMessage) throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task")
                        .param("taskDescription", invalidDescription)
                        .param("taskDueDate", "01/01/3025")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("taskDescriptionErrorMessage", expectedErrorMessage));
    }

    static Stream<Arguments> invalidDueDates() {
        // Code for getting yesterday's date provided from Stack Overflow: https://stackoverflow.com/questions/55394546/how-to-get-yesterday-instance-from-calendar/55394637
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);

        return Stream.of(
                Arguments.of("3025/01/01", TaskService.TASK_DUE_DATE_INVALID_FORMAT),
                Arguments.of("01-01-3025", TaskService.TASK_DUE_DATE_INVALID_FORMAT),
                Arguments.of(sdf.format(calendar.getTime()), TaskService.TASK_DUE_DATE_NOT_IN_FUTURE),
                Arguments.of("30/02/3025", TaskService.TASK_DUE_DATE_INVALID_DATE)
        );
    }
    @ParameterizedTest
    @MethodSource("invalidDueDates")
    void testPostTaskForm_invalidInputDueDate_invalidDueDateMessage(String invalidDueDate, String expectedErrorMessage)
            throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", invalidDueDate)
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("taskDueDateErrorMessage", expectedErrorMessage));
    }

    @Test
    void testGetEditTaskForm_TaskFound() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(get("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("renoId", record.getId()))
                .andExpect(model().attribute("renoName", record.getName()))
                .andExpect(model().attribute("taskId", task.getId()))
                .andExpect(model().attribute("taskName", task.getName()))
                .andExpect(model().attribute("taskIcon", task.getIcon()))
                .andExpect(model().attribute("newTaskName", task.getName()))
                .andExpect(model().attribute("taskDescription", task.getDescription()))
                .andExpect(model().attribute("descriptionLength", task.getDescription().length() + "/512"))
                .andExpect(model().attribute("taskDueDate", task.getDueDate()))
                .andExpect(model().attribute("renoRooms", "[" + String.join("`", record.getRooms().stream().map(Room::getName).toList()) + "]"))
                .andExpect(model().attribute("taskRooms", task.getRooms().stream().map(Room::getName).toList()))
                .andExpect(model().attribute("mode", "edit"));
    }

    @Test
    void testGetEditTaskForm_TaskNotFound() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation",
                new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(get("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(2L))
                        .param("taskName", task.getName())
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("error"));
    }

    @Test
    void testPostEditTaskForm_TaskNotFound() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(2L))
                        .param("taskName", task.getName())
                        .param("newTaskName", "New Task Name")
                        .param("taskDescription", "New Task Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .principal(mockPrincipal))
                .andExpect(view().name("error"));
    }

    @Test
    void testPostEditTaskForm_validInputWithoutRooms_callsTaskRepository() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation",
                new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task Name", "Task Description", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("newTaskName", "New Task Name")
                        .param("taskDescription", "New Task Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .param("search", "false-")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name="
                        + record.getName()
                        + "&id="+record.getId() + "&search=false-"));

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(taskCaptor.capture());
        Task capturedTask = taskCaptor.getValue();
        Assertions.assertEquals("New Task Name", capturedTask.getName());
        Assertions.assertEquals("New Task Description", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
    }

    @Test
    void testPostEditTaskForm_validInputWithRooms_callsTaskRepository() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation",
                new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        List<Room> testRooms = List.of(new Room("Kitchen"), new Room("Bathroom"), new Room("Laundry"));
        record.setRooms(testRooms);
        for (Room room : testRooms) {
            room.setRenovationRecord(record);
        }

        Task task = new Task("Task Name", "Task Description", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("newTaskName", "New Task Name")
                        .param("taskDescription", "New Task Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "Kitchen`Laundry")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name="
                        + record.getName()
                        + "&id="+record.getId()
                        + "&search=false"));

        ArgumentCaptor<Task> taskCaptor = ArgumentCaptor.forClass(Task.class);
        Mockito.verify(taskRepository).save(taskCaptor.capture());
        Task capturedTask = taskCaptor.getValue();
        Assertions.assertEquals("New Task Name", capturedTask.getName());
        Assertions.assertEquals("New Task Description", capturedTask.getDescription());
        Assertions.assertEquals("01/01/3025", capturedTask.getDueDate());
        Assertions.assertEquals(List.of("Kitchen", "Laundry"), capturedTask.getRooms().stream().map(Room::getName).toList());
    }

    @ParameterizedTest
    @MethodSource("invalidNames")
    void testPostEditTaskForm_invalidInputName_invalidNameMessage(String invalidName, String expectedErrorMessage)
            throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("newTaskName", invalidName)
                        .param("taskDescription", "New Task Description")
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("newTaskNameErrorMessage", expectedErrorMessage));
    }

    @ParameterizedTest
    @MethodSource("invalidDescriptions")
    void testPostEditTaskForm_invalidInputDescription_invalidDescriptionMessage(
            String invalidDescription, String expectedErrorMessage) throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("newTaskName", "New Task Name")
                        .param("taskDescription", invalidDescription)
                        .param("taskDueDate", "01/01/3025")
                        .param("selectedRooms", "")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("taskDescriptionErrorMessage", expectedErrorMessage));
    }

    @ParameterizedTest
    @MethodSource("invalidDueDates")
    void testPostEditTaskForm_invalidInputDueDates_invalidDescriptionMessage(
            String invalidDueDate, String expectedErrorMessage) throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Task task = new Task("Task", "Task", null);
        task.setId(1L);
        task.setRenovationRecord(record);
        record.setTasks(List.of(task));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(taskRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(task));

        mockMvc.perform(post("/my-renovations/edit-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("taskId", Long.toString(task.getId()))
                        .param("taskName", task.getName())
                        .param("newTaskName", "New Task Name")
                        .param("taskDescription", "New Task Description")
                        .param("taskDueDate", invalidDueDate)
                        .param("selectedRooms", "")
                        .param("search", "false")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("taskDueDateErrorMessage", expectedErrorMessage));
    }
}