package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 * This controller is a direct clone of the demo version which has been edited to create a login page
 */
@Controller
public class WebController {
    Logger logger = LoggerFactory.getLogger(WebController.class);
    UserService userService;

    /**
     * Redirects GET default url '/' to '/demo'
     * @return redirect to /demo
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");
        return "redirect:./sign-in";
    }

    /**
     * Gets the thymeleaf page representing the home page for the website.
     * @param name url query parameter of user's name
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user.
     * @return thymeleaf signInHomeTemplate file
     */
    @GetMapping("/sign-in")
    public String getTemplate(@RequestParam(name = "name", required = false, defaultValue = "World") String name,  Model model, Principal principal) {
        logger.info("GET /sign-in");
//        logger.info(String.valueOf(userService.userLoggedIn()));
        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("name", name);
        return "signInHomeTemplate";
    }

}
