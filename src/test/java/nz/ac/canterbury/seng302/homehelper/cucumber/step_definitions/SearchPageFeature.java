//package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;
//
//import io.cucumber.java.BeforeAll;
//import io.cucumber.java.en.Given;
//import io.cucumber.java.en.Then;
//import io.cucumber.java.en.When;
//import nz.ac.canterbury.seng302.homehelper.controller.HomePageController;
//import nz.ac.canterbury.seng302.homehelper.controller.SearchPageController;
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import nz.ac.canterbury.seng302.homehelper.entity.User;
//import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
//import org.junit.jupiter.api.Assertions;
//import org.mockito.Mockito;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
//import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.List;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//public class SearchPageFeature {
//    private static MockMvc mockMvc;
//    private static UserService userService;
//    private static SearchPageController searchPageController;
//    private static HomePageController homePageController;
//    private static RenovationRecordService renovationRecordService;
//    private static RenovationRecord renovationRecord;
//
//    @BeforeAll
//    public static void beforeAll() {
//        userService = Mockito.mock(UserService.class);
//        renovationRecordService = Mockito.mock(RenovationRecordService.class);
//        User user = new User("first", "last", "john@example.com", "P4$$word",
//                null, null);
//        searchPageController = new SearchPageController(renovationRecordService, userService);
//        homePageController = new HomePageController(renovationRecordService, userService);
//        UsernamePasswordAuthenticationToken authenticationToken = Mockito.mock(UsernamePasswordAuthenticationToken.class);
//        SecurityContext context = Mockito.mock(SecurityContext.class);
//        Mockito.when(context.getAuthentication()).thenReturn(authenticationToken);
//        Mockito.when(authenticationToken.getPrincipal()).thenReturn(user);
//        SecurityContextHolder.setContext(context);
//        Mockito.when(userService.getUser("john@example.com")).thenReturn(user);
//    }
//    //AC3
//    @Given("I am logged in")
//    public void i_am_logged_in() throws Exception{
//        mockMvc = MockMvcBuilders.standaloneSetup(homePageController).build();
//        mockMvc.perform(MockMvcRequestBuilders.get("/home")
//                        .principal(() -> "john@example.com"))
//                .andExpect(MockMvcResultMatchers.status().isOk())
//                .andExpect(MockMvcResultMatchers.model().attributeExists("loggedIn"))
//                .andExpect(MockMvcResultMatchers.model().attribute("loggedIn", true))
//                .andExpect(MockMvcResultMatchers.view().name("homepage"));
//    }
//
//    @When("I press the Browse Renovations button")
//    public void i_press_the_button() throws Exception{
//        mockMvc = MockMvcBuilders.standaloneSetup(searchPageController).build();
//        mockMvc.perform(get("/search")
//                        .principal(() -> "john@example.com"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("searchResultsTemplate"));
//    }
//    @Then("I see a list of public renovation records sorted by more recently created ones in descending order.")
//    public void i_see_a_list_of_public_renovation_records_sorted_by_more_recently_created_ones_in_descending_order() {
//        List<RenovationRecord> renovations = new ArrayList<>();
//        renovations.add(new RenovationRecord("name", "description",
//                null, "john@example.com"));
//        renovations.add(new RenovationRecord("name2", "description2",
//                null, "john@example.com"));
//        renovations.add(new RenovationRecord("name3", "description3",
//                null, "john@example.com"));
//        List<LocalDateTime> createdDates = renovations.stream()
//                .map(RenovationRecord::getCreatedTimestamp)
//                .toList();
//
//
//        List<LocalDateTime> sorted = new ArrayList<>(createdDates);
//        sorted.sort(Comparator.reverseOrder());
//
//
//        Assertions.assertEquals(sorted, createdDates);
//    }
//}
