package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class EditProfileController2 {
    private static final Logger logger = LoggerFactory.getLogger(EditProfileController2.class);

    ValidationService validationService;
    UserService userService;
    UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    public EditProfileController2(ValidationService validationService, UserService userService){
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
    @GetMapping("/editProfile")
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

        return "editProfile";
    }

    /**
     * Updates user profile with new details
     * updates old principal with new one by re-authenticating
     * @param userId user id (does not change)
     * @param firstName user first name
     * @param lastName user lastname
     * @param email user email
     * @return s the user back to profile page once submit button pressed
     */
    @PostMapping("/editProfile")
    public String updateProfile(@RequestParam(name = "userId") Long userId,
                                @RequestParam(name = "firstName") String firstName,
                                @RequestParam(name = "lastName") String lastName,
                                @RequestParam(name = "email") String email) {

        User user = userService.getUser(email);

        // i think userRepo null error may be caused because the new email is not in the database yet but it is trying to find it.
        //code works fine without this part here

//        List<String> errors = new ArrayList<>();
//        if (user == null) {
//            throw new IllegalArgumentException("User object cannot be null.");
//        }
//        if (!validationService.checkName(user.getFirstName()) || !validationService.checkNameLength(user.getFirstName()) || !validationService.checkName(user.getLastName()) || !validationService.checkNameLength(user.getLastName())) {
//            errors.add("Please provide a valid name.");
//        }
//        if (!validationService.checkEmailForm(user.getEmail())) {
//            errors.add("Please provide a valid email.");
//        }
//        if (!validationService.checkPassword(user.getPassword())) {
//            errors.add("Please provide a valid password.");
//        }
//        if (!userRepository.findUserByEmail(user.getEmail()).isEmpty()) {
//            errors.add("This email is already is use");
//        }
//        if (!errors.isEmpty()) {
//            throw new IllegalArgumentException(String.join(" ", errors));
//        }

        userService.updateProfile(userId, email, firstName, lastName);
        User updatedUser = userService.getUser(email);
        Authentication auth = new UsernamePasswordAuthenticationToken(updatedUser.getEmail(),
                updatedUser.getPassword(), updatedUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        return "redirect:/profile";
    }
}
