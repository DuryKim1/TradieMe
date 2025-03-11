package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.DemoFormController;
import nz.ac.canterbury.seng302.homehelper.controller.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.internal.matchers.Null;
import org.springframework.ui.Model;

public class RegistrationFromControllerTest {

    @Test
    void testRegistrationForm_WithParameters_NoFirstName() {
        UserService userService = Mockito.mock(UserService.class);
        ValidationService validationService = Mockito.mock(ValidationService.class);
        RegistrationFormController registrationFormController = new RegistrationFormController(validationService, userService);

        Model model = Mockito.mock(Model.class);

        String viewName = registrationFormController.submitRegistration("", "Banner", "123@456.co", "Ab123$", "Ab123$", model);
        Assertions.assertEquals("registrationForm", viewName);
        Mockito.verify(model).addAttribute("firstName", "");
        Mockito.verify(model).addAttribute("lastName", "Banner");
        Mockito.verify(model).addAttribute("email", "123@456.co");
        Mockito.verify(model).addAttribute("password", "Ab123$");
        Mockito.verify(model).addAttribute("secondPassword", "Ab123$");
        Mockito.verify(model).addAttribute("errorMessage", "First name cannot be empty");


    }

}