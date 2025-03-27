package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.ForgotPasswordEmailFormController;
import nz.ac.canterbury.seng302.homehelper.entity.ResetPasswordToken;
import nz.ac.canterbury.seng302.homehelper.repository.ResetPasswordTokenRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.ResetPasswordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class ForgotPassWordEmailFormTest {
//    private final ResetPasswordTokenRepository resetPasswordTokenRepository = Mockito.mock(ResetPasswordTokenRepository.class);
//    private final EmailService emailService = mock(EmailService.class);
//
//    @Autowired
//    private TaskScheduler taskScheduler;
//    @Autowired
//    private ValidationService validationService;
//    @Autowired
//    private UserService userService;
//
//    private final ResetPasswordService resetPasswordService = new ResetPasswordService(resetPasswordTokenRepository, taskScheduler);
//    private final ForgotPasswordEmailFormController forgotPasswordEmailFormController = new ForgotPasswordEmailFormController(
//            validationService, userService, resetPasswordService, emailService, taskScheduler);
//    private MockMvc mockMvc;
    @Autowired
    private ForgotPasswordEmailFormController forgotPasswordEmailFormController;

    private MockMvc mockMvc;

    @Autowired
    private ValidationService validationService;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(forgotPasswordEmailFormController).build();
    }

    @Test
    void testPostWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/forgotPassword")
                .param("email", "invalid"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("email", "invalid"))
                .andExpect(model().attribute("errorMessage", "Email address must be in the form 'jane@doe.nz'"));
    }

    @Test
    void testPostWithValidEmail() throws Exception {
        mockMvc.perform(post("/forgotPassword")
                .param("email", "test@doe.nz"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("confirmationMessage", "An email was sent to the address if it was recognised"));
    }

//    @Test
//    void createAndEmailToken_input_output() throws Exception {
//        when(validationService.checkEmailForm(any())).thenReturn(true);
//        mockMvc.perform(post("/forgotPassword")
//                        .param("email", "john@example.com"))
//                .andExpect(status().isOk())
//                .andExpect(model().attribute("confirmationMessage", "An email was sent to the address if it was recognised"));
////        verify(resetPasswordService, times(1)).addResetPasswordToken(any(ResetPasswordToken.class));
//        forgotPasswordEmailFormController.createAndEmailToken("john@example.com", Mockito.mock(Model.class));
//        verify(resetPasswordTokenRepository, times(1)).save(any());
//    }
}
