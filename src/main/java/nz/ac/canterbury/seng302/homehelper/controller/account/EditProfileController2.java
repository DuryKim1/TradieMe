package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class EditProfileController2 {
    ValidationService validationService;
    UserService userService;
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
        model.addAttribute("loggedIn", true);
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("email", user.getEmail());

        return "editProfile";
    }

    @PostMapping("/editProfile")
    public String updateProfile(@RequestParam(name = "firstName") String firstName,
                                @RequestParam(name = "lastName") String lastName,
                                @RequestParam(name = "email") String email,
                                Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        String currentEmail = principal.getName();
        User user = userService.getUser(currentEmail);


        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);

        userService.updateProfile(user);

        model.addAttribute("loggedIn", true);
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("email", user.getEmail());

        return "redirect:/profile";
    }
}
