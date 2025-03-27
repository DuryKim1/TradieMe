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

    @GetMapping("/registrationCode")
    public String registrationCode(
            @RequestParam(name = "verificationCode", required = false, defaultValue = "") String verificationCode,
            @RequestParam(name = "errorMessage", required = false, defaultValue = "") String errorMessage,
            Principal principal,
            Model model) {
        // redirecting users that are not logged in or don't need their account verified
        if (principal == null || (userService.getUser(principal.getName())).getVerificationCode() == null) {
            return "redirect:./home";
        }
        logger.info("GET /registrationCode");
        model.addAttribute("verificationCode", verificationCode.trim());
        model.addAttribute("errorMessage", errorMessage);
        return "registrationCode";
    }

    @PostMapping("registrationCode")
    public String registrationCodeSubmit(
            @RequestParam(name = "verificationCode", required = false, defaultValue = "") String verificationCode,
            Principal principal,
            Model model,
            HttpServletRequest request) {
        logger.info("POST /registrationCode");

        User currentUser = userService.getUser(principal.getName());
        if (verificationCode.equals(currentUser.getVerificationCode())) {
            userService.updateUserToBeVerified(currentUser);
//        currentUser.grantAuthority("ROLE_USER");
//        userService.addUser(currentUser);
//        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(currentUser.getEmail(), currentUser.getPassword(), currentUser.getAuthorities());
//        Authentication auth = authenticationManager.authenticate(token);
//        if (auth.isAuthenticated()) {
//            SecurityContextHolder.getContext().setAuthentication(auth);
//            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
//        }

            return "redirect:./profile";
        } else {
            String errorMessage = "Wrong code!";
            model.addAttribute("verificationCode", verificationCode.trim());
            model.addAttribute("errorMessage", errorMessage);
            return "redirect:./registrationCode";
        }
//        user.grantAuthority("ROLE_USER");
//        userService.addUser(newUser);
//        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password, newUser.getAuthorities());
//        Authentication auth = authenticationManager.authenticate(token);
//        if (auth.isAuthenticated()) {
//            SecurityContextHolder.getContext().setAuthentication(auth);
//            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
//        }
    }
}

