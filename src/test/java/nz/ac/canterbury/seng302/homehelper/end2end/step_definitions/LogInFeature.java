package nz.ac.canterbury.seng302.homehelper.end2end.step_definitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LogInFeature {
    @Given("I connect to the system's main URL")
    public void i_connect_to_the_system_s_main_url() {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl);
    }
    @When("I see the home page")
    public void i_see_the_home_page() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("it includes a button labelled {string}")
    public void it_includes_a_button_labelled(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
}
