package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.UpdatePasswordController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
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

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private User testUser;
    private Principal authentication;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(updatePasswordController).build();
        testUser = new User("Jane", "Doe", "jane@example.com", passwordEncoder.encode("P4$$word"),
                null, userService.generateValidationCode());
        testUser.grantAuthority("ROLE_USER");
        authentication = new UsernamePasswordAuthenticationToken(testUser.getEmail(), null, testUser.getAuthorities());
    }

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

        when(userService.getUser(authentication.getName())).thenReturn(testUser);

        mockMvc.perform(post("/update-password")
                        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, authentication)
                        .param("currentPassword", "notP4$$word")
                        .param("newPassword", "newP4$$word" )
                        .param("confirmPassword", "newP4$$word")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attribute("errorMessage", "Your old password is incorrect"));

    }

    @Test
    void testPostUpdatePassword_DifferentPasswords() throws Exception {

        when(userService.getUser(authentication.getName())).thenReturn(testUser);

        mockMvc.perform(post("/update-password")
                        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, authentication)
                        .principal(authentication)
                        .param("currentPassword", "P4$$word")
                        .param("newPassword", "newP4$$word" )
                        .param("confirmPassword", "newtP4$$word"))
                .andExpect(status().isOk())
                .andExpect(view().name("updatePasswordTemplate"))
                .andExpect(model().attribute("errorMessage", "The new passwords do not match"));

    }


    @Test
    void testPostUpdatePassword_Success() throws Exception {
        when(userService.getUser(authentication.getName())).thenReturn(testUser);

        mockMvc.perform(post("/update-password")
                        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, authentication)
                        .principal(authentication)
                        .param("currentPassword", "P4$$word")
                        .param("newPassword", "newP4$$word" )
                        .param("confirmPassword", "newP4$$word"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:./profile"));
//        ArgumentCaptor<User> updatePasswordCaptor = ArgumentCaptor.forClass(User.class);
//        verify(userRepository).updatePasswordWithUserEmail(updatePasswordCaptor.capture().getEmail(), updatePasswordCaptor.capture().getPassword());
        verify(userRepository).updatePasswordWithUserEmail(anyString(), anyString());
    }

}
