//package nz.ac.canterbury.seng302.homehelper.integration.controller;
//
//import jakarta.annotation.PostConstruct;
//import nz.ac.canterbury.seng302.homehelper.controller.account.EditProfileController;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
//import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.security.Principal;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//public class EditProfileControllerIntegrationTest {
//    @Autowired
//    private ValidationService validationService;
//    @Autowired
//    private UserService userService;
//    @Autowired
//    private EditProfileController editProfileController;
//    private MockMvc mockMvc;
//    @PostConstruct
//    public void setup() {
//        mockMvc = MockMvcBuilders.standaloneSetup(editProfileController).build();
//    }
//
//    @Test
//    void testEditProfileForm_WithValidValues() throws Exception {
//        mockMvc.perform(get("/editProfile")
//                        .param("email", "testemail@test.com")
//                        .param("firstName", "John")
//                        .param("lastName", "Cena"))
//                .andExpect(status().isOk())
//                .andExpect(model().attribute("email", "testemail@test.com"))
//    }
//}
