package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.TaskFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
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
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.net.URI;
import java.security.Principal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class TaskFormControllerIntegrationTest {
    @Autowired
    private TaskFormController taskFormController;
    private MockMvc mockMvc;
    @Autowired
    private TaskService taskService;
    @MockBean
    private RenovationRecordService renovationRecordService;
    @MockBean
    private TaskRepository taskRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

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
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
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
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(get("/my-renovations/create-task")
                        .param("name", "Renovation")
                        .param("id", Long.toString(2L))
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));
    }

    @Test
    void testPostTaskForm_validInputWithoutRooms_callsTaskRepository() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task 1")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "3025-01-01")
                        .param("selectedRooms", "")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name=" + new URI(null, null, record.getName(), null).toASCIIString() + "&id=" + record.getId()));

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
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task 1")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "3025-01-01")
                        .param("selectedRooms", "Kitchen`Laundry")
                        .principal(mockPrincipal))
                .andExpect(view().name("redirect:/my-renovations/details?name=" + new URI(null, null, record.getName(), null).toASCIIString() + "&id=" + record.getId()));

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
                Arguments.of(""),
                Arguments.of("Task !"),
                Arguments.of("Task #"),
                Arguments.of("Task ()"),
                Arguments.of("Task :")
        );
    }
    @ParameterizedTest
    @MethodSource("invalidNames")
    void testPostTaskForm_invalidInputName_invalidNameMessage(String invalidName) throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", invalidName)
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", "3025-01-01")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("errorMessage", "Invalid input: Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes"));
    }

    @Test
    void testPostTaskForm_invalidInputDescriptionBlank_invalidDescriptionMessage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task")
                        .param("taskDescription", "")
                        .param("taskDueDate", "3025-01-01")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("errorMessage", "Invalid input: Task description cannot be empty"));
    }

    static Stream<Arguments> invalidDescriptions() {
        return Stream.of(
                Arguments.of("Description".repeat(1000)),
                Arguments.of("A".repeat(513))
        );
    }
    @ParameterizedTest
    @MethodSource("invalidDescriptions")
    void testPostTaskForm_invalidInputDescriptionOver512Characters_invalidDescriptionMessage(String invalidDescription) throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task")
                        .param("taskDescription", invalidDescription)
                        .param("taskDueDate", "3025-01-01")
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("errorMessage", "Invalid input: Task description must be 512 characters or less"));
    }

    @Test
    void testPostTaskForm_invalidInputDueDate_invalidDueDateMessage() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(), String.valueOf(mockPrincipal.getName()));
        record.setId(1L);
        Mockito.when(renovationRecordService.getRecordById(record.getId())).thenReturn(record);

        // Code for getting yesterday's date provided from Stack Overflow: https://stackoverflow.com/questions/55394546/how-to-get-yesterday-instance-from-calendar/55394637
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);

        mockMvc.perform(post("/my-renovations/create-task")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("newTaskName", "Task")
                        .param("taskDescription", "Task 1 Description")
                        .param("taskDueDate", sdf.format(calendar.getTime()))
                        .principal(mockPrincipal))
                .andExpect(view().name("taskFormTemplate"))
                .andExpect(model().attribute("errorMessage", "Invalid input: Due date must be in the future"));
    }
}