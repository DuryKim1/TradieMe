package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller for the registration code form
 */
@Controller
public class RegistrationCodeController {

    private final Logger logger = LoggerFactory.getLogger(RegistrationCodeController.class);
    private final UserService userService;
    private final ValidationService validationService;
    private AuthenticationManager authenticationManager;

    @Autowired
    public RegistrationCodeController(UserService userService, ValidationService validationService) {
        this.userService = userService;
        this.validationService = validationService;
    }

    /**
     * Displays the form for inputting the verification code sent by a registatration email
     * If code is expired, expired code page is displayed instead
     * @param verificationCode verifitcation code
     * @param errorMessage error message
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf registrationCode
     */
    @GetMapping("/registrationCode")
    public String registrationCode(
            @RequestParam(name = "verificationCode", required = false, defaultValue = "") String verificationCode,
            @RequestParam(name = "errorMessage", required = false) String errorMessage,
            Principal principal,
            Model model) {
        // redirecting users that are not logged in or don't need their account verified
//        if (principal != null && (userService.getUser(principal.getName())) == null) {
//            logger.info("GET /registrationCode");
//            model.addAttribute("verificationCode", verificationCode.trim());
//            model.addAttribute("errorMessage", errorMessage);
//            return "registrationCode";
//        } else
            if (principal != null && userService.getUser(principal.getName()) != null &&(userService.getUser(principal.getName())).getVerificationCode() == null) {
            return "redirect:/home";
        }
        logger.info("GET /registrationCode");
        model.addAttribute("verificationCode", verificationCode.trim());
        model.addAttribute("errorMessage", errorMessage);
        return "registrationCode";
    }

    /**
     * Posts the verification code to activate the user's account
     * If code is expired, expired code page is displayed instead
     * @param verificationCode verification code entered int the form
     * @param principal the currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf registrationCode
     */
    @PostMapping("registrationCode")
    public String registrationCodeSubmit(
            @RequestParam(name = "verificationCode", required = false, defaultValue = "") String verificationCode,
            Principal principal,
            Model model) {
        logger.info("POST /registrationCode");
//        if (principal != null && (userService.getUser(principal.getName())) == null) {
//            String errorMessage = "Signup code invalid";
//            model.addAttribute("verificationCode", verificationCode.trim());
//            model.addAttribute("errorMessage", errorMessage);
//            return "registrationCode";
//        }
//        User currentUser = userService.getUser(principal.getName());

        try {
            User currentUser = userService.getUser(principal.getName());
            if (!verificationCode.equals(currentUser.getVerificationCode())) {
                throw new RuntimeException("Error when validating verification code");
            }
            userService.updateUserToBeVerified(currentUser);
            return "redirect:/logout?error=Your account has been activated, please log in";
        } catch (Exception e) {
            String errorMessage = "Signup code invalid";
            model.addAttribute("verificationCode", verificationCode.trim());
            model.addAttribute("errorMessage", errorMessage);
            return "registrationCode";
        }
    }
}
