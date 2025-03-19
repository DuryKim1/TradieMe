package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

public class RegistrationFromControllerTest {

    @Test
    void testRegistrationForm_DefaultValues() {
        UserService userService = Mockito.mock(UserService.class);
        ValidationService validationService = Mockito.mock(ValidationService.class);
        EmailService emailService = Mockito.mock(EmailService.class);
        RegistrationFormController registrationFormController = new RegistrationFormController(validationService, userService, emailService);

        Model model = Mockito.mock(Model.class);
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);

        String viewName = registrationFormController.registration("", "", "", "", "", null, model);
        Assertions.assertEquals("registrationForm", viewName);
        Mockito.verify(model).addAttribute("firstName", "");
        Mockito.verify(model).addAttribute("lastName", "");
        Mockito.verify(model).addAttribute("email", "");
        Mockito.verify(model).addAttribute("password", "");
        Mockito.verify(model).addAttribute("secondPassword", "");
        Mockito.verify(model).addAttribute("errorMessage", null);
    }
}