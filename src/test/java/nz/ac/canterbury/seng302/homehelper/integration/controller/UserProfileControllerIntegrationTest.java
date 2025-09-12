package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.UserProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class UserProfileControllerIntegrationTest {
    @Autowired
    private UserProfileController userProfileController;
    @Autowired
    private UserService userService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private Principal principal;

    private MockMvc mockMvc;
    private User user1;
    private User user2;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileController).build();
        user1 = new User("John", "Doe", "john@doe.nz", "P4$$word", null, null);
        user1.setId(1L);
        user2 = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user2.setId(2L);
        when(principal.getName()).thenReturn("john@doe.nz");
        when(userRepository.findByEmailContainingIgnoreCase("john@doe.nz")).thenReturn(user1);
        when(userRepository.findByEmailContainingIgnoreCase("jane@doe.nz")).thenReturn(user2);
        when(userRepository.findUserById(user1.getId())).thenReturn(user1);
        when(userRepository.findUserById(user2.getId())).thenReturn(user2);
    }

    @Test
    public void getProfile_OwnUserIdGiven_OwnProfileReturned() throws Exception {
        mockMvc.perform(get("/profile")
                    .param("userId", user1.getId().toString())
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfileTemplate"))
                .andExpect(model().attribute("profileUser", user1))
                .andExpect(model().attribute("ownProfile", true));
    }

    @Test
    public void getProfile_DifferentUserIdGiven_DifferentProfileReturned() throws Exception {
        mockMvc.perform(get("/profile")
                        .param("userId", user2.getId().toString())
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfileTemplate"))
                .andExpect(model().attribute("profileUser", user2))
                .andExpect(model().attribute("ownProfile", false));
    }
}
