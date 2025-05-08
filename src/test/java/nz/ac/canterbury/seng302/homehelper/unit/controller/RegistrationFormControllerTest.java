package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.ui.Model;

public class RegistrationFormControllerTest {

    @Test
    void testRegistrationForm_DefaultValues() {
        UserService userService = Mockito.mock(UserService.class);
        ValidationService validationService = Mockito.mock(ValidationService.class);
        EmailService emailService = Mockito.mock(EmailService.class);
        TaskScheduler taskScheduler = Mockito.mock(TaskScheduler.class);
        LocationService locationService = Mockito.mock(LocationService.class);
        RegistrationFormController registrationFormController = new RegistrationFormController(validationService, userService, emailService, taskScheduler, locationService);

        Model model = Mockito.mock(Model.class);

        String viewName = registrationFormController.registration(model);
        Assertions.assertEquals("registrationForm", viewName);
        Mockito.verify(model).addAttribute("firstName", "");
        Mockito.verify(model).addAttribute("lastName", "");
        Mockito.verify(model).addAttribute("email", "");
        Mockito.verify(model).addAttribute("password", "");
        Mockito.verify(model).addAttribute("secondPassword", "");
        Mockito.verify(model).addAttribute("streetAddress", "");
        Mockito.verify(model).addAttribute("suburb", "");
        Mockito.verify(model).addAttribute("city", "");
        Mockito.verify(model).addAttribute("postcode", "");
        Mockito.verify(model).addAttribute("country", "");
    }
}