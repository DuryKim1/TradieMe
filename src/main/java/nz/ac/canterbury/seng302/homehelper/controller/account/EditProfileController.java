package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class EditProfileController {
    private static final Logger logger = LoggerFactory.getLogger(EditProfileController.class);
    ValidationService validationService;
    UserService userService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    public EditProfileController(ValidationService validationService, UserService userService, AuthenticationManager authenticationManager){
        this.validationService = validationService;
        this.userService = userService;
    }

    /**
     * Checks if user exists/is logged in, if not redirects to login.
     * Fetches user data and model is used to display it on the edit profile page.
     * @param model shows previously existing details
     * @param principal is used to access details from currently authenticated user
     * @return
     */
    @GetMapping("/edit-profile")
    public String editProfile(Model model, Principal principal){
        if (principal == null) {
            return "redirect:/login";
        }
        String email = principal.getName();

        User user = userService.getUser(email);
        model.addAttribute("userId", user.getId());
        model.addAttribute("loggedIn", true);
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("password", "");

        return "editProfileTemplate";
    }

    /**
     * Updates user profile with new details
     * updates old principal with new one by re-authenticating
     *
     * @param userId    user id (does not change)
     * @param firstName user first name
     * @param lastName  user lastname
     * @param email     user email
     */
    @PostMapping("/edit-profile")
    public String updateProfile(@RequestParam(name = "userId") Long userId,
                              @RequestParam(name = "firstName") String firstName,
                              @RequestParam(name = "lastName") String lastName,
                              @RequestParam(name = "email") String email,
                              Model model, HttpServletRequest request, HttpServletResponse response) {

        try {
            try {
                userService.checkUpdate(userId, firstName, lastName, email);
            } catch (IllegalArgumentException e) {
                logger.info("Exception caught");
                model.addAttribute("userId", userId);
                model.addAttribute("firstName", firstName.trim());
                model.addAttribute("lastName", lastName.trim());
                model.addAttribute("email", email.trim());
                model.addAttribute("errorMessage", e.getMessage());
                return "editProfileTemplate";
            }
            userService.updateProfile(userId, email, firstName, lastName);
            User updatedUser = userService.getUserById(userId);
            logger.info(updatedUser.getId().toString());
            logger.info(email);

            //SecurityContextHolder.clearContext();

            Authentication authentication = new UsernamePasswordAuthenticationToken(email, updatedUser.getPassword(), updatedUser.getAuthorities());
            Authentication auth = authenticationManager.authenticate(authentication);
            SecurityContextHolder.getContext().setAuthentication(auth);

            logger.info("Updated Authentication: " + SecurityContextHolder.getContext().getAuthentication().getPrincipal());


            logger.info("redirect");
            return "redirect:/profile";


        } catch(IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("userId", userId);
            model.addAttribute("firstName", firstName.trim());
            model.addAttribute("lastName", lastName.trim());
            model.addAttribute("email", email.trim());
            model.addAttribute("errorMessage", e.getMessage());
            return "editProfileTemplate";
        }
    }
}
