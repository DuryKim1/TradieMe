package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.account.EditProfileController;
import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

public class LocationSupportFeature {
    private static String viewName;
    private static Model model;
    private static MockMvc mockMvc;
    private static UserService userService;
    private static ValidationService validationService;
    private static EmailService emailService;
    private static TaskScheduler taskScheduler;
    private static RenovationRecordService renovationRecordService;
    private static ImageService imageService;
    private static Principal principal;
    private static HttpServletRequest request;
    private static User user;
    private static RenovationRecord renovationRecord;
    private static LocationService locationService;


    @BeforeAll
    public static void beforeAll() {
        userService = Mockito.mock(UserService.class);
        validationService = Mockito.mock(ValidationService.class);
        locationService = Mockito.mock(LocationService.class);
        emailService = Mockito.mock(EmailService.class);
        taskScheduler = Mockito.mock(TaskScheduler.class);
        renovationRecordService = Mockito.mock(RenovationRecordService.class);
        imageService = Mockito.mock(ImageService.class);
        principal = Mockito.mock(Principal.class);
    }

    @Given("I register to the system")
    public void i_register_to_the_system() {
        RegistrationFormController registrationFormController = new RegistrationFormController(validationService, userService, emailService, taskScheduler, locationService);
        model = Mockito.mock(Model.class);
        viewName = registrationFormController.registration(model);
        mockMvc = MockMvcBuilders.standaloneSetup(registrationFormController).build();
        Assertions.assertEquals("registrationForm", viewName);
    }

    @Given("I edit my profile on the edit profile page")
    public void i_edit_my_profile_on_the_edit_profile_page() {
        user = new User("John", "Doe", "john@example.com", "P4$$word",
                null, null);
        user.setId(1L);
        user.setStreetAddress("");
        user.setSuburb("");
        user.setCity("");
        user.setPostcode("");
        user.setCountry("");

        Mockito.when(principal.getName()).thenReturn("john@example.com");
        Mockito.when(userService.getUser(Mockito.anyString())).thenReturn(user);

        EditProfileController editProfileController = new EditProfileController(userService, renovationRecordService, imageService, locationService);
        model = Mockito.mock(Model.class);
        viewName = editProfileController.editProfile(model, principal);
        mockMvc = MockMvcBuilders.standaloneSetup(editProfileController).build();

        Assertions.assertEquals("editProfileTemplate", viewName);
    }

    @Given("I create a renovation record on the add renovation record page")
    public void i_create_a_renovation_record_on_the_add_renovation_record_page() {
        RenovationFormController renovationFormController = new RenovationFormController(renovationRecordService, locationService);
        model = Mockito.mock(Model.class);
        request = Mockito.mock(HttpServletRequest.class);
        viewName = renovationFormController.getCreateRenovationRecordForm("", model, request);
        mockMvc = MockMvcBuilders.standaloneSetup(renovationFormController).build();
        Assertions.assertEquals("renovationForm", viewName);
    }

    @Given("I edit a renovation record on the edit renovation record page")
    public void i_edit_a_renovation_record_on_the_edit_renovation_record_page() {
        renovationRecord = new RenovationRecord("Title", "Description", List.of(), "john@example.com");
        renovationRecord.setId(1L);
        renovationRecord.setStreetAddress("");
        renovationRecord.setSuburb("");
        renovationRecord.setCity("");
        renovationRecord.setPostcode("");
        renovationRecord.setCountry("");

        Mockito.when(principal.getName()).thenReturn("john@example.com");
        Mockito.when(renovationRecordService.getRecordById(Mockito.anyLong())).thenReturn(renovationRecord);

        RenovationFormController renovationFormController = new RenovationFormController(renovationRecordService, locationService);
        model = Mockito.mock(Model.class);
        request = Mockito.mock(HttpServletRequest.class);
        viewName = renovationFormController.getEditRenovationRecordForm(renovationRecord.getId(),
                renovationRecord.getName(), principal, model, request);
        mockMvc = MockMvcBuilders.standaloneSetup(renovationFormController).build();

        Assertions.assertEquals("renovationForm", viewName);
    }

    @When("I am asked to supply my details on the registration page")
    public void i_am_asked_to_supply_my_details_on_the_registration_page() throws Exception {
        mockMvc.perform(get("/registration-form"))
                .andExpect(model().attribute("firstName", ""))
                .andExpect(model().attribute("lastName", ""))
                .andExpect(model().attribute("email", ""))
                .andExpect(model().attribute("password", ""))
                .andExpect(model().attribute("secondPassword", ""));
    }

    @When("I am asked to supply my location details on the edit profile page")
    public void i_am_asked_to_supply_my_location_details_on_the_edit_profile_page() throws Exception {
        mockMvc.perform(get("/edit-profile")
                        .principal(principal))
                .andExpect(model().attribute("firstName", user.getFirstName()))
                .andExpect(model().attribute("lastName", user.getLastName()))
                .andExpect(model().attribute("email", user.getEmail()));
    }

    @When("I am asked to supply the renovation details on the add renovation record page")
    public void i_am_asked_to_supply_the_renovation_details_on_the_add_renovation_record_page() throws Exception {
        mockMvc.perform(get("/my-renovations/create-renovation"))
                .andExpect(model().attribute("renoName", ""))
                .andExpect(model().attribute("renoDescription", ""))
                .andExpect(model().attribute("descLen", "0/512"));
    }

    @When("I am asked to supply the renovation details on the edit renovation record page")
    public void i_am_asked_to_supply_the_renovation_details_on_the_edit_renovation_record_page() throws Exception {
        mockMvc.perform(get("/my-renovations/edit-renovation")
                        .principal(principal)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", renovationRecord.getName()))
                .andExpect(model().attribute("renoName", renovationRecord.getName()))
                .andExpect(model().attribute("renoDescription", renovationRecord.getDescription()))
                .andExpect(model().attribute("descLen", renovationRecord.getDescription().length()+"/512"))
                .andExpect(model().attribute("renoRooms",
                        "["+String.join("`", renovationRecord.getRooms().stream().map(Room::getName).toList())+"]"));
    }

    @Then("I can optionally supply my location on the edit profile page")
    public void i_can_optionally_supply_my_location_on_the_edit_profile_page() throws Exception {
        mockMvc.perform(get("/edit-profile")
                        .principal(principal))
                .andExpect(model().attribute("streetAddress", ""))
                .andExpect(model().attribute("suburb", ""))
                .andExpect(model().attribute("city", ""))
                .andExpect(model().attribute("postcode", ""))
                .andExpect(model().attribute("country", ""));
    }

    @Then("I can optionally supply my location on the registration page")
    public void i_can_optionally_supply_my_location_on_the_registration_page() throws Exception {
        mockMvc.perform(get("/registration-form"))
                .andExpect(model().attribute("streetAddress", ""))
                .andExpect(model().attribute("suburb", ""))
                .andExpect(model().attribute("city", ""))
                .andExpect(model().attribute("postcode", ""))
                .andExpect(model().attribute("country", ""));
    }

    @Then("I can optionally supply a location for that renovation on the add renovation record page")
    public void i_can_optionally_supply_a_location_for_that_renovation_on_the_add_renovation_record_page() throws Exception {
        mockMvc.perform(get("/my-renovations/create-renovation"))
                .andExpect(model().attribute("streetAddress", ""))
                .andExpect(model().attribute("suburb", ""))
                .andExpect(model().attribute("city", ""))
                .andExpect(model().attribute("postcode", ""))
                .andExpect(model().attribute("country", ""));
    }

    @Then("I can optionally supply a location for that renovation on the edit renovation record page")
    public void i_can_optionally_supply_a_location_for_that_renovation_on_the_edit_renovation_record_page() throws Exception {
        mockMvc.perform(get("/my-renovations/edit-renovation")
                        .principal(principal)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", renovationRecord.getName()))
                .andExpect(model().attribute("streetAddress", ""))
                .andExpect(model().attribute("suburb", ""))
                .andExpect(model().attribute("city", ""))
                .andExpect(model().attribute("postcode", ""))
                .andExpect(model().attribute("country", ""));
    }
}
