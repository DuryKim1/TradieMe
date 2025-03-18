//package nz.ac.canterbury.seng302.homehelper.controller.account;
//
//import jakarta.servlet.http.HttpServletRequest;
//import nz.ac.canterbury.seng302.homehelper.controller.WebController;
//import nz.ac.canterbury.seng302.homehelper.entity.User;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
//import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.security.Principal;
//
///**
// * controller for edit profile page
// */
//@Controller
//public class EditProfileController {
//    ValidationService validationService;
//    private final UserService userService;
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//    @Autowired
//    private AuthenticationManager authenticationManager;
//
//    Logger logger = LoggerFactory.getLogger(EditProfileController.class);
//
//    public EditProfileController(UserService userService) {
//        this.userService = userService;
//    }
//
//    /**
//     * Gets the thymeleaf page representing the home page for the website.
//     *
//     * @param name      url query parameter of user's name
//     * @param model     (map-like) representation of data to be used in thymeleaf display
//     * @param principal the currently authenticated user.
//     * @return thymeleaf signIn file
//     */
//    @GetMapping("/editProfile")
//    public String editProfile(@RequestParam(name = "name", required = false, defaultValue = "World") String name, Model model, Principal principal) {
//        logger.info("GET /editProfile");
//
//        if (principal == null) {
//            return "redirect:/login";
//        }
//        String email = principal.getName();
//        User user = userService.getUser(email);
//
//
//        model.addAttribute("loggedIn", true);
//        model.addAttribute("email", email);
//        model.addAttribute("firstName", user.getFirstName());
//        model.addAttribute("lastName", user.getLastName());
//        model.addAttribute("name", name != null ? name : email);
//        return "editProfile";
//    }
//
//    /**
//     * posts user with all of their information. If they have input the information in the right format then it
//     * updates user details and sends them to their profile page. If not then it remakes the form and displays the error
//     * message.
//     * @param firstName the first name of the user
//     * @param lastName the last name of the user
//     * @param email the users email
//     * @param password the users password
//     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
//     *              with values being set to relevant parameters provided
//     * @return thymeleaf "registrationForm" if there was an error else take them to their new profile page
//     */
//    @PostMapping("/editProfile")
//
//    public String updateProfile(@RequestParam(name = "firstName") String firstName,
//                                @RequestParam(name = "lastName") String lastName,
//                                @RequestParam(name = "email") String email,
//                                @RequestParam(name = "password") String password,
//                                Model model, HttpServletRequest request, Principal principal) {
//        logger.info("GET /registration");
//        boolean error = false;
//        String loggedInEmail = principal.getName();
//        if (validationService.checkStringEmpty(firstName)) {
//            model.addAttribute("errorMessage", "First name cannot be empty");
//            error = true;
//        } else if (!validationService.checkName(firstName)) {
//            model.addAttribute("errorMessage", "First name must only include letters, spaces, hyphens or apostrophes");
//            error = true;
//        } else if (!validationService.checkNameLength(firstName)) {
//            model.addAttribute("errorMessage", "First name must be 64 characters long or less");
//            error = true;
//        } else if (!validationService.checkName(lastName)) {
//            model.addAttribute("errorMessage", "Last name must only include letters, spaces, hyphens or apostrophes");
//            error = true;
//        } else if (!validationService.checkNameLength(lastName)) {
//            model.addAttribute("errorMessage", "Last name must be 64 characters long or less");
//            error = true;
//        } else if (!validationService.checkEmailForm(email)) {
//            model.addAttribute("errorMessage", "Email address must be in the form 'jane@doe.nz'");
//            error = true;
//        } else if (!validationService.checkPassword(password)) {
//            model.addAttribute("errorMessage", "Your password must be at least 8 " +
//                    "characters long and include at least one uppercase letter, one lowercase letter, one number" +
//                    ", and one special character.");
//            error = true;
//        }
//        if (error) {
//            logger.warn("Form submission error: " + model.getAttribute("errorMessage"));
//            model.addAttribute("firstName", firstName.trim());
//            model.addAttribute("lastName", lastName.trim());
//            model.addAttribute("email", email.trim());
//            model.addAttribute("password", password.trim());
//            return "registrationForm";
//        } else {
//            User existingUser = userService.getUser(loggedInEmail);
//            if (!email.equals(existingUser.getEmail())) {
//                if (userService.getUser(email) != null) {
//                    model.addAttribute("errorMessage", "Email address already in use");
//                    model.addAttribute("firstName", firstName.trim());
//                    model.addAttribute("lastName", lastName.trim());
//                    model.addAttribute("email", email.trim());
//                    model.addAttribute("password", password.trim());
//                    return "editProfile";
//                }
//            }
//            existingUser.setFirstName(firstName);
//            existingUser.setLastName(lastName);
//            existingUser.setEmail(email);
//
//            if (!password.trim().isEmpty()) {
//                String hashedPassword = passwordEncoder.encode(password);
//                existingUser.setPassword(hashedPassword);
//            }
//            userService.updateProfile(existingUser);
//            return "userProfile";
//        }
//    }
//}