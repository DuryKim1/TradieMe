package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Random;

/**
 * The Service Class for the registration form
 * Note the @link{Autowired} annotation giving us access to the @link{ValidationService} class automatically
 */
@Controller
public class RegistrationFormController {
    Logger logger = LoggerFactory.getLogger(RegistrationFormController.class);

    ValidationService validationService;
    UserService userService;
    EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    public RegistrationFormController(ValidationService validationService, UserService userService, EmailService emailService) {
        this.validationService = validationService;
        this.userService = userService;
        this.emailService = emailService;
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
                               Model model) {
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
        logger.info("POST /registration");

        try {
            User checkerUser = new User(firstName, lastName, email, password);
            userService.validateUser(checkerUser, secondPassword);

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

            Random r = new Random();
            String registrationCode = String.format("%04d", Integer.valueOf(r.nextInt(1001)));

            emailService.sendEmail(email, "test", "Here is your sign up code: \n\n" + registrationCode + "\n\nif you didn’t register, ignore this email, and your account will be deleted in 10 minutes.");

            return "redirect:./registrationCode";

        } catch(IllegalArgumentException e){
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("firstName", firstName.trim());
            model.addAttribute("lastName", lastName.trim());
            model.addAttribute("email", email.trim());
            model.addAttribute("password", password.trim());
            model.addAttribute("secondPassword", secondPassword.trim());
            model.addAttribute("errorMessage", e.getMessage());
            return "registrationForm";
        }
    }
}
