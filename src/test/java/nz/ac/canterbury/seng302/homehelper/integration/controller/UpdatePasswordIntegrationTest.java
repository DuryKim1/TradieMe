package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.UpdatePasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import java.security.Principal;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class UpdatePasswordIntegrationTest {

    @Autowired
    private UpdatePasswordController updatePasswordController;

    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @Mock
    private Principal principal;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//    private UsernamePasswordAuthenticationToken authentication;
//    private User testUser;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(updatePasswordController).build();
    }

//    @BeforeEach
//    public void before() {
//        testUser = new User("Jane", "Doe", "jane@example.com", "P4$$word");
//        testUser.grantAuthority("ROLE_USER");
//        userRepository.save(testUser);
//        authentication = new UsernamePasswordAuthenticationToken(testUser.getEmail(), null, testUser.getAuthorities());
//    }

//    @AfterEach
//    public void after() {
//        userRepository.deleteAll();
//    }

    @Test
    void testGetUpdatePassword_DefaultValues() throws Exception {
        mockMvc.perform(get("/update-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attributeDoesNotExist("errorMessage"));
    }

    @Test
    void testGetUpdatePassword_ErrorMessages() throws Exception {
        mockMvc.perform(get("/update-password")
                        .param("errorMessage", "Your old password is incorrect"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attribute("errorMessage", "Your old password is incorrect"));
    }

    @Test
    void testPostUpdatePassword_IncorrectPassword() throws Exception {
        Principal principal = Mockito.mock(Principal.class);
        User testUser = new User("Jane", "Doe", "jane@example.com", passwordEncoder.encode("P4$$word"));
        testUser.grantAuthority("ROLE_USER");
//        when(principal.getName()).thenReturn("jane@example.com");
//        when(userRepository.findUserByEmail("jane@example.com")).thenReturn(Optional.of(testUser));
        when(userService.getUser(principal.getName())).thenReturn(testUser);

        mockMvc.perform(post("/update-password")
//                        .principal(authentication)
                        .param("currentPassword", "notP4$$word")
                        .param("newPassword", "newP4$$word" )
                        .param("confirmPassword", "newP4$$word"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attribute("errorMessage", "Your old password is incorrect"));

    }

    @Test
    void testPostUpdatePassword_DifferentPasswords() throws Exception {
        User testUser = new User("Jane", "Doe", "jane@example.com", passwordEncoder.encode("P4$$word"));
        testUser.grantAuthority("ROLE_USER");
        when(userService.getUser(principal.getName())).thenReturn(testUser);

        mockMvc.perform(post("/update-password")
//                        .principal(authentication)
                        .param("currentPassword", "P4$$word")
                        .param("newPassword", "newP4$$word" )
                        .param("confirmPassword", "newtP4$$word"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attribute("errorMessage", "The new passwords do not match"));

    }


    @Test
    void testPostUpdatePassword_Success() throws Exception {
        mockMvc.perform(post("/update-password")
//                        .principal(authentication)
                    .param("currentPassword", "P4$$word")
                    .param("newPassword", "newP4$$word" )
                    .param("confirmPassword", "newP4$$word"))
            .andExpect(status().isOk())
            .andExpect(view().name("userProfile"));
        ArgumentCaptor<User> updatePasswordCaptor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository).updatePasswordWithUserEmail(updatePasswordCaptor.getValue().getEmail(), updatePasswordCaptor.getValue().getPassword());
    }

}
