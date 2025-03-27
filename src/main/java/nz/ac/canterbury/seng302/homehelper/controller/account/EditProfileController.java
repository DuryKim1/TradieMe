package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.ImageService;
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
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

@Controller
public class EditProfileController {
    private static final Logger logger = LoggerFactory.getLogger(EditProfileController.class);

    ValidationService validationService;
    UserService userService;
    UserRepository userRepository;
    ImageService imageService;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;



    @Autowired
    public EditProfileController(ValidationService validationService, UserService userService, ImageService imageService){
        this.validationService = validationService;
        this.userService = userService;
        this.imageService = imageService;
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
        if (user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "images/" + user.getProfilePicture());
        }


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
                                @RequestParam(name = "email") String email,
                                Model model) {
        try {
            User user = userService.getUserById(userId);
            userService.checkUpdate(firstName, lastName, email);
            userService.updateProfile(userId, email, firstName, lastName, user.getProfilePicture());
            User updatedUser = userService.getUserById(userId);
            Authentication auth = new UsernamePasswordAuthenticationToken(updatedUser.getEmail(),
                    updatedUser.getPassword(), updatedUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            request.getSession().setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
            return "redirect:/profile";
                //problem with email is in profile part
        } catch (IllegalArgumentException e) {
            logger.warn("Form submission error: " + e.getMessage());
            model.addAttribute("userId", userId);
            model.addAttribute("firstName", firstName.trim());
            model.addAttribute("lastName", lastName.trim());
            model.addAttribute("email", email.trim());
            model.addAttribute("errorMessage", e.getMessage());
            return "editProfile";
        }
    }

    /**
     * Updates the user profile picture
     * @param userId The users ID stored in a hidden input in the form
     * @param submittedFile The file which the user has submitted
     * @param model The representation of data for the thymeleaf display
     * @return The edit profile template
     * @throws IOException Have to check if directory exists
     */
    @PostMapping("/updateImage")
    public String updateUserImage(@RequestParam(name = "userId") Long userId,
                                  @RequestParam(name = "submittedFile") MultipartFile submittedFile,
                                  Model model) throws IOException {
        try {
            imageService.validateImage(submittedFile);
            User user = userService.getUserById(userId);
            imageService.saveImage(submittedFile, user);
            User newImage = userService.getUserById(userId);
            model.addAttribute("userId", user.getId());
            model.addAttribute("userIdMain", user.getId());
            model.addAttribute("firstName", user.getFirstName().trim());
            model.addAttribute("lastName", user.getLastName().trim());
            model.addAttribute("email", user.getEmail().trim());
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "images/" + user.getProfilePicture());
            }
            return "redirect:/editProfile";
        } catch (IOException | IllegalArgumentException e) {
            User user = userService.getUserById(userId);
            model.addAttribute("userId", user.getId());
            model.addAttribute("firstName", user.getFirstName().trim());
            model.addAttribute("lastName", user.getLastName().trim());
            model.addAttribute("email", user.getEmail().trim());
            model.addAttribute("errorMessage", e.getMessage());
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "images/" + user.getProfilePicture());
            }
            return "editProfile";
        }

    }

}
