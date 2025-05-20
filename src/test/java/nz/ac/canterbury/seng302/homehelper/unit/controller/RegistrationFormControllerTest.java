package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.LocationQueryService;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;

public class RegistrationFormControllerTest {

    @Test
    void testRegistrationForm_DefaultValues() {
        UserService userService = Mockito.mock(UserService.class);
        EmailService emailService = Mockito.mock(EmailService.class);
        TaskScheduler taskScheduler = Mockito.mock(TaskScheduler.class);
        LocationService locationService = Mockito.mock(LocationService.class);
        PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
        AuthenticationManager authenticationManager = Mockito.mock(AuthenticationManager.class);
        LocationQueryService locationQueryService = Mockito.mock(LocationQueryService.class);
        RegistrationFormController registrationFormController = new RegistrationFormController(userService, emailService,
                taskScheduler, locationService, passwordEncoder, authenticationManager, locationQueryService);

        Model model = Mockito.mock(Model.class);

        String viewName = registrationFormController.registration(model, Mockito.mock(HttpServletRequest.class), Mockito.mock(HttpSession.class));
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