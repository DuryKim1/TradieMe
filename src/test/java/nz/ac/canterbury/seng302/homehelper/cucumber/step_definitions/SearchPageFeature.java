package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.BeforeAll;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.account.LoginController;
import org.h2.engine.Session;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class SearchPageFeature {
    private static Model model;
    private static MockMvc mockMvc;
    private static LoginController loginController;
    private static MockHttpSession session;

    @BeforeAll
    public static void beforeAll() {
        model = Mockito.mock(Model.class);
        loginController = Mockito.mock(LoginController.class);
        session = Mockito.mock(MockHttpSession.class);
//        mockMvc = MockMvcBuilders.standaloneSetup(loginController)
//                .addFilter(springSecurityFilterChain)
//                .build();
    }

    //AC3
    @Given("I am logged in")
    public void i_am_logged_in() throws Exception{
        mockMvc.perform(post("/login")
                        .param("username", "john@example.com")
                        .param("password", "p4$$word"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("home"));
    }

    @When("I press the {string} button")
    public void i_press_the_button(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("I see a list of public renovation records sorted by more recently created ones in descending order.")
    public void i_see_a_list_of_public_renovation_records_sorted_by_more_recently_created_ones_in_descending_order() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
}
