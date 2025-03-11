package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

/**
 * The Service Class for the registration form
 * Note the @link{Autowired} annotation giving us access to the @link{ValidationService} class automatically
 */
@Controller
public class RegistrationFormController {
    Logger logger = LoggerFactory.getLogger(RegistrationFormController.class);

    ValidationService validationService;
    UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;
    private CustomAuthenticationProvider customAuthenticationProvider;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    public RegistrationFormController(ValidationService validationService, UserService userService) {
        this.validationService = validationService;
        this.userService = userService;
    }

    /**
     * displays the registration form it accepts and displays the results of the previous form if the user did not input
     * their details correctly
     * @param firstName previous firstName entered into form to be displayed
     * @param lastName previous lastName entered into form to be displayed
     * @param email previous email entered into form to be displayed
     * @param password previous password entered into form to be displayed
     * @param secondPassword previous secondPassword entered into form to be displayed
     * @param errorMessage previous error message from the last submitted form
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return thymeleaf registrationForm
     */
    @GetMapping("/registrationForm")
    public String registration(@RequestParam(name = "firstName", required = false, defaultValue = "") String firstName,
                               @RequestParam(name = "lastName", required = false, defaultValue = "") String lastName,
                               @RequestParam(name = "email", required = false, defaultValue = "") String email,
                               @RequestParam(name = "password", required = false, defaultValue = "") String password,
                               @RequestParam(name = "secondPassword", required = false, defaultValue = "") String secondPassword,
                               @RequestParam(name="errorMessages", required = false) String errorMessage,
                               Model model, HttpServletRequest request) {
        logger.info("GET /registration");
        model.addAttribute("firstName", firstName.trim());
        model.addAttribute("lastName", lastName.trim());
        model.addAttribute("email", email.trim());
        model.addAttribute("password", password.trim());
        model.addAttribute("secondPassword", secondPassword.trim());
        model.addAttribute("errorMessage", errorMessage);

        return "registrationForm";
    }

    /**
     * posts a new user with all of their information. If they have input the information in the right format then it
     * creates a new user and sends them to their profile page. If not then it remakes the form and displays the error
     * message.
     * @param firstName the first name of the user
     * @param lastName the last name of the user
     * @param email the users email
     * @param password the users password
     * @param secondPassword the users password typed in again to make sure that they got it write
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *              with values being set to relevant parameters provided
     * @return thymeleaf "registrationForm" if there was an error else take them to their new profile page
     */
    // TODO change the redirect upon Success to the right thing
    @PostMapping("/registrationForm")
    public String submitRegistration(@RequestParam(name = "firstName") String firstName,
                                     @RequestParam(name = "lastName") String lastName,
                                     @RequestParam(name = "email") String email,
                                     @RequestParam(name = "password") String password,
                                     @RequestParam(name = "secondPassword") String secondPassword,
                                     Model model, HttpServletRequest request) {
        logger.info("GET /registration");
        boolean error = false;
        if (validationService.checkStringEmpty(firstName)) {
            model.addAttribute("errorMessage", "First name cannot be empty");
            error = true;
        } else if (!validationService.checkName(firstName)) {
            model.addAttribute("errorMessage", "First name must only include letters, spaces, hyphens or apostrophes");
            error = true;
        } else if (!validationService.checkNameLength(firstName)) {
            model.addAttribute("errorMessage", "First name must be 64 characters long or less");
            error = true;
        }  else if (!validationService.checkName(lastName)) {
            model.addAttribute("errorMessage", "Last name must only include letters, spaces, hyphens or apostrophes");
            error = true;
        } else if (!validationService.checkNameLength(lastName)) {
            model.addAttribute("errorMessage", "Last name must be 64 characters long or less");
            error = true;
        } else if (!validationService.checkEmailForm(email)) {
            model.addAttribute("errorMessage", "Email address must be in the form 'jane@doe.nz'");
            error = true;
        } else if (!validationService.checkEmailUniqueness(email)) {
            model.addAttribute("errorMessage", "This email address is already in use");
        } else if (!validationService.checkPassword(password)) {
            model.addAttribute("errorMessage", "Your password must be at least 8 " +
                    "characters long and include at least one uppercase letter, one lowercase letter, one number" +
                    ", and one special character.");
            error = true;
        } else if (!validationService.passwordMatch(password, secondPassword)) {
            model.addAttribute("errorMessage", "Passwords do not match");
            error = true;
        }

        if (error) {
            logger.warn("Form submission error: " + model.getAttribute("errorMessage"));
            model.addAttribute("firstName", firstName.trim());
            model.addAttribute("lastName", lastName.trim());
            model.addAttribute("email", email.trim());
            model.addAttribute("password", password.trim());
            model.addAttribute("secondPassword", secondPassword.trim());
            //model.addAttribute("errorMessage")
            return "registrationForm";
        } else {
            String hashedPassword = passwordEncoder.encode(password);
            User newUser = new User(firstName, lastName, email, hashedPassword);
            newUser.grantAuthority("ROLE_USER");
            userService.addUser(newUser);
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password, newUser.getAuthorities());
            Authentication auth = authenticationManager.authenticate(token);
            if (auth.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(auth);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }
            return "redirect:./profile";

        }

    }


}
