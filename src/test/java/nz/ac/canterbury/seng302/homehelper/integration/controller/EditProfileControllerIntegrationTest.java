package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.EditProfileController;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
public class EditProfileControllerIntegrationTest {
    @Autowired
    private ValidationService validationService;
    @Autowired
    private UserService userService;
    @Autowired
    private EditProfileController editProfileController;
    private MockMvc mockMvc;
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(editProfileController).build();
    }
    @BeforeEach
    public void before() {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");
    }

    @Test
    void testEditProfileForm_WithValidValues() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "John")
                        .param("lastName", "Cena"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "John"))
                .andExpect(model().attribute("lastName", "Cena"));
    }

    @Test
    void testEditProfileForm_WithBlankFirstName() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "")
                        .param("lastName", "Cena"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", ""))
                .andExpect(model().attribute("lastName", "Cena"))
                .andExpect(model().attribute("errorMessage", "First name cannot by empty"));
    }

    @Test
    void testEditProfileForm_WithBlankLastName() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "John")
                        .param("lastName", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "John"))
                .andExpect(model().attribute("lastName", ""))
                .andExpect(model().attribute("errorMessage", "Last name cannot by empty"));
    }

    @Test
    void testEditProfileForm_InvalidCharacterFirstName() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "John!")
                        .param("lastName", "Cena"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "John!"))
                .andExpect(model().attribute("lastName", "Cena"))
                .andExpect(model().attribute("errorMessage", "First name must " +
                        "only include letters, spaces, hyphens or apostrophe"));
    }

    @Test
    void testEditProfileForm_InvalidCharacterLastName() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "John")
                        .param("lastName", "Cena$"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "John"))
                .andExpect(model().attribute("lastName", "Cena$"))
                .andExpect(model().attribute("errorMessage", "Last name must " +
                        "only include letters, spaces, hyphens or apostrophe"));
    }

    @Test
    void testEditProfileForm_FirstNameTooLong() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn" +
                                "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn" +
                                "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn")
                        .param("lastName", "Cena"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn" +
                        "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn" +
                        "JohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohnJohn"))
                .andExpect(model().attribute("lastName", "Cena"))
                .andExpect(model().attribute("errorMessage", "First name must be 64 characters long or less"));
    }

    @Test
    void testEditProfileForm_LastNameTooLong() throws Exception {
        mockMvc.perform(get("/editProfile")
                        .param("email", "testemail@test.com")
                        .param("firstName", "John")
                        .param("lastName", "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena" +
                                "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena" +
                                "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "testemail@test.com"))
                .andExpect(model().attribute("firstName", "John"))
                .andExpect(model().attribute("lastName", "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena" +
                        "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena" +
                        "CenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCenaCena"))
                .andExpect(model().attribute("errorMessage", "Last name must be 64 characters long or less"));
    }

//    @Test
//    void testEditProfileForm_InvalidEmail() throws Exception {
//        mockMvc(get("/editProfile"))
//    }

}
