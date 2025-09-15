package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.controller.account.UserProfileController;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.Rating;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RatingRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RatingService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class TradieRatingFeature {
    @Autowired
    private JobDetailsController jobDetailsController;
    @Autowired
    private UserProfileController userProfileController;
    @Autowired
    private UserService userService;
    @Autowired
    private RatingService ratingService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RatingRepository ratingRepository;
    @Autowired
    private Principal principal;

    private MockMvc mockMvc;
    private MvcResult mvcResult;
    private User sendingUser;
    private User receivingUser;

    @Before("@TradieRatings")
    public void setup() {
        userRepository.deleteAll();
        ratingRepository.deleteAll();

        when(principal.getName()).thenReturn("jane@doe.nz");
        sendingUser = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        sendingUser.setId(1L);
        receivingUser = new User("John", "Doe", "john@doe.nz", "P4$$word", null, null);
        receivingUser.setId(2L);
        userService.addUser(sendingUser);
        userService.addUser(receivingUser);
    }

    @Given("A tradie has no ratings")
    public void a_tradie_has_no_ratings() {
        assertEquals(0, receivingUser.getReceivedRatings().size());
    }

    @Given("A tradie has a rating of {int}")
    public void a_tradie_has_a_rating_of(Integer ratingValue) {
        Rating rating = new Rating(ratingValue, receivingUser, null);
        ratingService.addRating(rating);
        receivingUser.setReceivedRatings(List.of(rating));
        assertEquals(1, receivingUser.getReceivedRatings().size());
    }

    @Given("I submit a rating of {int} to a tradie")
    public void i_submit_a_rating_of_to_a_tradie(Integer rating) throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(jobDetailsController).build();
        String ratingJson = "[{\"tradieId\": \""+receivingUser.getId()+"\", \"rating\": \""+rating+"\"}]";
        mockMvc.perform(post("/rate-tradie")
                        .param("ratings", ratingJson)
                        .principal(principal))
                .andExpect(status().is3xxRedirection());
    }

    @When("I go to the tradie's profile page")
    public void i_go_to_the_tradie_s_profile_page() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileController).build();
        mvcResult = mockMvc.perform(get("/profile")
                    .param("userId", receivingUser.getId().toString())
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("userProfileTemplate"))
                .andReturn();
    }

    @Then("The average rating on their profile page is {double}")
    public void the_average_rating_on_their_profile_page_is(double rating) {
        User tradie = (User) mvcResult.getModelAndView().getModel().get("profileUser");
        assertEquals(rating, tradie.getAverageRating());
    }
}
