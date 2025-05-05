package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.apache.el.parser.AstSetData;
import org.springframework.security.core.Authentication;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@ActiveProfiles("test")
public class RegistrationFormControllerIntegrationTest {
    @Autowired
    private RegistrationFormController registrationFormController;

    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private AuthenticationManager authenticationManager;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ValidationService validationService;

    @Autowired
    private TaskScheduler taskScheduler;

    @PostConstruct
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(registrationFormController).build(); }

    @Test
    public void registrationFormTest() throws Exception {
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.isAuthenticated()).thenReturn(true);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(auth);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/registration-form")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("email", "john@example.com")
                .param("password", "P4$$word")
                .param("secondPassword", "P4$$word")
                .param("streetAddress", "123 ABC Street")
                .param("suburb", "ABC")
                .param("city", "ABC")
                .param("postcode", "123")
                .param("country", "ABC"));

        ArgumentCaptor<User> argument = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository).save(argument.capture());
        User user = argument.getValue();
        Assertions.assertEquals("John", user.getFirstName());
        Assertions.assertEquals("Doe", user.getLastName());
        Assertions.assertEquals("john@example.com", user.getEmail());
        Assertions.assertEquals("123 ABC Street", user.getStreetAddress());
        Assertions.assertEquals("ABC", user.getSuburb());
        Assertions.assertEquals("ABC", user.getCity());
        Assertions.assertEquals("123", user.getPostcode());
        Assertions.assertEquals("ABC", user.getCountry());
    }

    @Test
    public void registrationFormTestWithNoLocation() throws Exception {
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.isAuthenticated()).thenReturn(true);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(auth);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/registration-form")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("email", "john@example.com")
                .param("password", "P4$$word")
                .param("secondPassword", "P4$$word")
                .param("streetAddress", "")
                .param("suburb", "")
                .param("city", "")
                .param("postcode", "")
                .param("country", ""));

        ArgumentCaptor<User> argument = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository).save(argument.capture());
        User user = argument.getValue();
        Assertions.assertEquals("John", user.getFirstName());
        Assertions.assertEquals("Doe", user.getLastName());
        Assertions.assertEquals("john@example.com", user.getEmail());
        Assertions.assertNull(user.getStreetAddress());
        Assertions.assertNull(user.getSuburb());
        Assertions.assertNull(user.getCity());
        Assertions.assertNull(user.getPostcode());
        Assertions.assertNull(user.getCountry());
    }

    @Test
    public void registrationFormTestWithNoStreetAddress() throws Exception {
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.isAuthenticated()).thenReturn(true);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(auth);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/registration-form")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("email", "john@example.com")
                .param("password", "P4$$word")
                .param("secondPassword", "P4$$word")
                .param("streetAddress", "")
                .param("suburb", "sub")
                .param("city", "city")
                .param("postcode", "post")
                .param("country", "country"));

        ArgumentCaptor<User> argument = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository, Mockito.never()).save(argument.capture());
    }

    @Test
    public void registrationFormTestWithOnlyStreetAddress() throws Exception {
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.isAuthenticated()).thenReturn(true);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(auth);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/registration-form")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("email", "john@example.com")
                .param("password", "P4$$word")
                .param("secondPassword", "P4$$word")
                .param("streetAddress", "street")
                .param("suburb", "")
                .param("city", "")
                .param("postcode", "")
                .param("country", ""));

        ArgumentCaptor<User> argument = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository).save(argument.capture());
        User user = argument.getValue();

        Assertions.assertEquals("John", user.getFirstName());
        Assertions.assertEquals("Doe", user.getLastName());
        Assertions.assertEquals("john@example.com", user.getEmail());
        Assertions.assertEquals("street", user.getStreetAddress());
        Assertions.assertNull(user.getSuburb());
        Assertions.assertNull(user.getCity());
        Assertions.assertNull(user.getPostcode());
        Assertions.assertNull(user.getCountry());
    }

    @Test
    public void registrationFormTestWithStreetAddressAndCity() throws Exception {
        Authentication auth = Mockito.mock(Authentication.class);
        Mockito.when(auth.isAuthenticated()).thenReturn(true);

        Mockito.when(authenticationManager.authenticate(Mockito.any(Authentication.class))).thenReturn(auth);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Mockito.when(securityContext.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/registration-form")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("email", "john@example.com")
                .param("password", "P4$$word")
                .param("secondPassword", "P4$$word")
                .param("streetAddress", "street")
                .param("suburb", "")
                .param("city", "city")
                .param("postcode", "")
                .param("country", ""));

        ArgumentCaptor<User> argument = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository).save(argument.capture());
        User user = argument.getValue();

        Assertions.assertEquals("John", user.getFirstName());
        Assertions.assertEquals("Doe", user.getLastName());
        Assertions.assertEquals("john@example.com", user.getEmail());
        Assertions.assertEquals("street", user.getStreetAddress());
        Assertions.assertNull(user.getSuburb());
        Assertions.assertEquals("city", user.getCity());
        Assertions.assertNull(user.getPostcode());
        Assertions.assertNull(user.getCountry());
    }
}
