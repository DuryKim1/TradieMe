package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class UpdateTaskIconControllerTest {

    private RenovationDetailsController renovationDetailsController;
    private TaskService taskService;
    private RenovationRecordService renovationRecordService;
    private ValidationService validationService;
    private RenovationRecordRepository renovationRecordRepository;
    private TaskRepository taskRepository;
    private MockMvc mockMvc;
    private LocationService locationService;
    private ModerationService moderationService;
    @Autowired
    private TagService tagService;
    @Autowired
    private TagRepository tagRepository;

    @PostConstruct
    public void setup() {
        taskRepository = Mockito.mock(TaskRepository.class);
        tagRepository = Mockito.mock(TagRepository.class);
        renovationRecordRepository = Mockito.mock(RenovationRecordRepository.class);
        renovationRecordService = new RenovationRecordService(renovationRecordRepository, Mockito.mock(RoomRepository.class), locationService);
        validationService = new ValidationService();
        moderationService = new ModerationService();
        taskService = new TaskService(taskRepository, Mockito.mock(RoomRepository.class), validationService);
        tagService = new TagService(tagRepository, validationService, moderationService);
        moderationService = Mockito.mock(ModerationService.class);
        renovationDetailsController = new RenovationDetailsController(renovationRecordService, Mockito.mock(UserService.class), taskService, tagService, validationService, moderationService);
        mockMvc = MockMvcBuilders.standaloneSetup(renovationDetailsController).build();
    }


    @Test
    void updateTaskIcon_IncorrectRenovationRecord_TakenToErrorPage() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);
        renovationRecord1.setTasks(new ArrayList<>());

        RenovationRecord renovationRecord2 = new RenovationRecord(
                "reno2","desc2", new ArrayList<>(), "jane@example.com" );
        renovationRecord2.setId(2L);

        Task task = new Task();
        task.setId(1L);
        task.setRenovationRecord(renovationRecord2);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(renovationRecordRepository.findById(2L)).thenReturn(Optional.of(renovationRecord2));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                        .param("id", renovationRecord1.getId().toString())
                        .param("taskId", task.getId().toString())
                        .param("selectedIcon", "")
                        .principal(principal))
                .andExpect(view().name("error"));
    }

    @Test
    void updateTaskIcon_IsValid_Redirected() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setRenovationRecord(renovationRecord1);
        renovationRecord1.setTasks(List.of(task));

        taskService.addTask(task);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                        .param("id", String.valueOf(renovationRecord1.getId().intValue()))
                        .param("taskId", String.valueOf(task.getId().intValue()))
                        .param("selectedIcon", "")
                        .principal(principal));
        verify(taskRepository, times(2)).save(any());
    }

    @Test
    void updateTaskIcon_IsNotAValidIcon_IconNotUpdated() throws Exception {
        RenovationRecord renovationRecord1 = new RenovationRecord(
                "reno1","desc1", new ArrayList<>(), "jane@example.com" );
        renovationRecord1.setId(1L);

        Task task = new Task();
        task.setId(1L);
        task.setRenovationRecord(renovationRecord1);
        renovationRecord1.setTasks(List.of(task));

        taskService.addTask(task);

        when(renovationRecordRepository.findById(1L)).thenReturn(Optional.of(renovationRecord1));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Principal principal = Mockito.mock(Principal.class);
        when(principal.getName()).thenReturn("jane@example.com");

        mockMvc.perform(post("/my-renovations/details/update-icon")
                .param("id", String.valueOf(renovationRecord1.getId().intValue()))
                .param("taskId", String.valueOf(task.getId().intValue()))
                .param("selectedIcon", "not an icon") // input not an icon
                .principal(principal));
        verify(taskRepository, times(1)).save(any());
    }
}
