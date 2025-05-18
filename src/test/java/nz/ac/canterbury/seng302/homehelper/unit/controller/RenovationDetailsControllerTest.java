package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RenovationDetailsControllerTest {
    @Mock
    private RenovationRecordService renovationRecordService;
    @Mock
    private TaskService taskService;
    @Mock
    private UserService userService;
    @Mock
    private TagService tagService;
    @InjectMocks
    private RenovationDetailsController renovationDetailsController;

    private Principal principal;
    private Model model;
    private RenovationRecord testRecord;
    private User testUser;

    @BeforeEach
    public void setUp() {
        principal = Mockito.mock(Principal.class);
        model = Mockito.mock(Model.class);

        testUser = new User("John", "Doe", "john@example.com", "P4$$word",
                null, null);
        testRecord = new RenovationRecord("Test", "Test",
                List.of(new Room("Room1"), new Room("Room2")), "john@example.com");
        testRecord.setId(1L);
        Task task = new Task("Test", "Test", "01/01/2025");
        task.setId(1L);
        testRecord.setTasks(List.of(task));
    }

    @Test
    public void getRenovationDetails_RenovationRecordExists_RenovationDetailsTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(testRecord.getId())).thenReturn(testRecord);
        Mockito.when(renovationRecordService.getRenovationRecordsByOwner(testUser.getEmail())).thenReturn(List.of(testRecord));
        Mockito.when(principal.getName()).thenReturn(testUser.getEmail());

        // Creating an empty Slice object was provided by ChatGPT
        Slice<Task> emptySlice = new SliceImpl<>(
                Collections.emptyList(),
                PageRequest.of(0, 10),
                false
        );
        Mockito.when(taskService.getTaskPages(1, testRecord)).thenReturn(emptySlice);

        Mockito.when(taskService.getPageList(1, testRecord)).thenReturn(List.of(1));
        Mockito.when(userService.getUser(testUser.getEmail())).thenReturn(testUser);

        String viewName = renovationDetailsController.getRenovationDetails(testRecord.getName(), testRecord.getId(),
                1,"false-0--", principal, model);

        Assertions.assertEquals("renovationDetailsTemplate", viewName);
        Mockito.verify(model).addAttribute("renoName", testRecord.getName());
        Mockito.verify(model).addAttribute("renoId", testRecord.getId());
        Mockito.verify(model).addAttribute("renoDescription", testRecord.getDescription());
        Mockito.verify(model).addAttribute("rooms", testRecord.getRooms());
        Mockito.verify(model).addAttribute("pages", List.of(1));
        Mockito.verify(model).addAttribute("taskPage", 1);
    }

    @Test
    public void getRenovationDetails_RenovationRecordDoesNotExist_ErrorTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(2L)).thenReturn(null);

        String viewName = renovationDetailsController.getRenovationDetails(testRecord.getName(), 2L,
                1, "", principal, model);

        Assertions.assertEquals("error", viewName);
    }

    @Test
    public void postTaskPageNumber_RenovationRecordExistsAndValidPageNumber_RedirectedToNewPage() {
        Mockito.when(renovationRecordService.getRecordById(testRecord.getId())).thenReturn(testRecord);
        Mockito.when(principal.getName()).thenReturn(testUser.getEmail());

        // Creating an empty Slice object was provided by ChatGPT
        Slice<Task> emptySlice = new SliceImpl<>(
                Collections.emptyList(),
                PageRequest.of(0, 10),
                false
        );
        Mockito.when(taskService.getTaskPages(1, testRecord)).thenReturn(emptySlice);

        Mockito.when(taskService.getPageList(1, testRecord)).thenReturn(List.of(1));

        String viewName = renovationDetailsController.postTaskPageNumber(testRecord.getName(), testRecord.getId(),
                1, "1", "false-0-", principal, model);

        Assertions.assertEquals("redirect:/my-renovations/details?name="
                +testRecord.getName()
                +"&id="+testRecord.getId()
                +"&task-page=1"
                +"&search=false-0-", viewName);
    }

    @Test
    public void postTaskPageNumber_RenovationRecordExistsAndInvalidPageNumber_RenovationDetailsTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(testRecord.getId())).thenReturn(testRecord);
        Mockito.when(principal.getName()).thenReturn(testUser.getEmail());

        // Creating an empty Slice object was provided by ChatGPT
        Slice<Task> emptySlice = new SliceImpl<>(
                Collections.emptyList(),
                PageRequest.of(0, 10),
                false
        );
        Mockito.when(taskService.getTaskPages(1, testRecord)).thenReturn(emptySlice);

        Mockito.when(taskService.getPageList(1, testRecord)).thenReturn(List.of(1));
        Mockito.when(userService.getUser(testUser.getEmail())).thenReturn(testUser);

        String viewName = renovationDetailsController.postTaskPageNumber(testRecord.getName(), testRecord.getId(),
                1, "2", "false-0--", principal, model);

        Assertions.assertEquals("renovationDetailsTemplate", viewName);
        Mockito.verify(model).addAttribute("renoName", testRecord.getName());
        Mockito.verify(model).addAttribute("renoId", testRecord.getId());
        Mockito.verify(model).addAttribute("renoDescription", testRecord.getDescription());
        Mockito.verify(model).addAttribute("rooms", testRecord.getRooms());
        Mockito.verify(model).addAttribute("pages", List.of(1));
        Mockito.verify(model).addAttribute("taskPage", 1);
    }

    @Test
    public void postTaskPageNumber_RenovationRecordDoesNotExist_ErrorTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(2L)).thenReturn(null);

        String viewName = renovationDetailsController.postTaskPageNumber(testRecord.getName(), 2L,
                1, "1", "false-0-", principal, model);

        Assertions.assertEquals("error", viewName);
    }

    @Test
    public void updateTaskIcon_RenovationRecordExistsAndTaskExists_RedirectedToRenovationDetailsPage() {
        Mockito.when(renovationRecordService.getRecordById(testRecord.getId())).thenReturn(testRecord);
        Mockito.when(principal.getName()).thenReturn(testUser.getEmail());

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String viewName = renovationDetailsController.updateTaskIcon(testRecord.getId(), 1L, "", principal, model, request);

        Assertions.assertEquals("redirect:null", viewName);
    }

    @Test
    public void updateTaskIcon_RenovationRecordDoesNotExist_ErrorTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(2L)).thenReturn(null);

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String viewName = renovationDetailsController.updateTaskIcon(2L, 1L, "", principal, model, request);

        Assertions.assertEquals("error", viewName);
    }

    @Test
    public void updateTaskIcon_RenovationRecordExistsAndTaskDoesNotExist_ErrorTemplateShown() {
        Mockito.when(renovationRecordService.getRecordById(testRecord.getId())).thenReturn(testRecord);
        Mockito.when(principal.getName()).thenReturn(testUser.getEmail());

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String viewName = renovationDetailsController.updateTaskIcon(testRecord.getId(), 2L, "", principal, model, request);

        Assertions.assertEquals("error", viewName);
    }
}
