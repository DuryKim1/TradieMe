package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.SearchPageController;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationDetailsController;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class SearchPageControllerTest {
    @Mock
    private RenovationRecordService renovationRecordService;
    @Autowired
    private SearchPageController searchPageController;
    @Mock
    private TaskService taskService;
    @Mock
    private UserService userService;
    @InjectMocks
    private RenovationDetailsController renovationDetailsController;
    @PostConstruct
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(searchPageController).build(); }

    private MockMvc mockMvc;
    private Principal principal;
    private Model model;
    private RenovationRecord publicTestRecord;
    private RenovationRecord privateTestRecord;
    private User testUser;
    private List<RenovationRecord> allTestRecords;
    private List<RenovationRecord> publicTestRecords;

    @BeforeEach
    public void setUp() {
        principal = Mockito.mock(Principal.class);
        model = Mockito.mock(Model.class);
        allTestRecords = new ArrayList<>();
        testUser = new User("John", "Doe", "john@example.com", "P4$$word",
                null, null);
        publicTestRecord = new RenovationRecord("public", "Test",
                List.of(new Room("Room1"), new Room("Room2")), "john@example.com");
        publicTestRecord.setId(1L);
        publicTestRecord.setPublic();
        allTestRecords.add(publicTestRecord);

    }

    @Test
    public void getPublicRenovationRecord() {
        privateTestRecord = new RenovationRecord("private", "Test2",
                List.of(new Room("Room3"), new Room("Room4")), "john@example.com");
        privateTestRecord.setId(1L);
        allTestRecords.add(privateTestRecord);
        List<RenovationRecord> publicRecords = allTestRecords.stream()
                .filter(RenovationRecord::getIsPublic).toList();
        Assertions.assertEquals(2, allTestRecords.size());
        Assertions.assertEquals(1, publicRecords.size());
        Assertions.assertEquals(publicRecords.getFirst().getId(), publicTestRecord.getId());
        Assertions.assertEquals(publicRecords.getFirst().getName(), publicTestRecord.getName());
        Assertions.assertEquals(publicRecords.getFirst().getUserEmail(), publicTestRecord.getUserEmail());
    }

    @Test
    public void getAllPublicRenovationRecords() {
        publicTestRecords = new ArrayList<>();
        for (int i = 0; i < 4; i++){
            allTestRecords.add(new RenovationRecord("name" + i, "description" + i,
                    null, "john@example.com"));
        }
        allTestRecords.get(0).setPublic();
        allTestRecords.get(2).setPublic();
        for (RenovationRecord record : allTestRecords) {
            if (record.getIsPublic()) {
                publicTestRecords.add(record);
            }
        }
        Assertions.assertEquals(5, allTestRecords.size());
        for (RenovationRecord record : publicTestRecords) {
            Assertions.assertTrue(record.getIsPublic());
        }
        Assertions.assertEquals(2, publicTestRecords.size());
        Assertions.assertEquals("public", publicTestRecords.getFirst().getName()); // beforeall contains the first public record
        Assertions.assertEquals("name1", publicTestRecords.get(1).getName());
        Assertions.assertEquals("john@example.com", publicTestRecords.getFirst().getUserEmail());
    }

    @Test
    public void testEmptySearchShowsPublicRenovations() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/search")
                        .param("searchString", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("publicRenovations"))
                .andExpect(model().attributeDoesNotExist("results"))
                .andExpect(view().name("searchResultsTemplate"));

    }

    @Test
    public void testSearchWithSearchString() throws Exception {
        String searchString = "example";
        mockMvc.perform(post("/search")
                        .param("searchString", searchString))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("./search?searchString=" + searchString));

        mockMvc.perform(get("/search")
                .param("searchString", searchString))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResultsTemplate"))
                .andExpect(model().attributeExists("results"))
                .andExpect(model().attributeDoesNotExist("publicRenovations"));
    }
}
