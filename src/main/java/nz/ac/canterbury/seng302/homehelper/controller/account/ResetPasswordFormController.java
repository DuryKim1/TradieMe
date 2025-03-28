package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.ResetPasswordToken;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.ResetPasswordService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller for the resetting password form
 */
@Controller
public class ResetPasswordFormController {

    Logger logger = LoggerFactory.getLogger(ResetPasswordFormController.class);

    private final ValidationService validationService;
    private final UserService userService;
    private final ResetPasswordService resetPasswordService;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;

    @Autowired
    public ResetPasswordFormController(
            ValidationService validationService,
            UserService userService,
            ResetPasswordService resetPasswordService) {
        this.validationService = validationService;
        this.userService = userService;
        this.resetPasswordService = resetPasswordService;
    }

    /**
     * Sets up the form page with empty inputs and no error message
     * @param model representation of data to be used in thymeleaf display
     * @return thymeleaf reset password form template.
     */
    @GetMapping("/ResetPassword")
    public String resetPassword(@RequestParam(name = "token") String token,
                                Model model) {
        logger.info("get /ResetPassword");
        if (resetPasswordService.getByToken(token) == null) {
            return "redirect:/login";
        }
        model.addAttribute("token", token);
        return "resetPasswordFormTemplate";
    }

    @PostMapping("/ResetPassword")
    public String submitReset(@RequestParam(name = "password") String password,
                              @RequestParam(name = "confirmPassword") String confirmPassword,
                              @RequestParam(name = "token") String token,
                              Principal principal,
                              Model model) {

        logger.info("post /ResetPassword");
        if (resetPasswordService.getByToken(token) == null) {
            logger.info("1");
            return "redirect:/login";
        }
        if (!validationService.checkPassword(password)) {
            model.addAttribute("password", password);
            model.addAttribute("confirmPassword", confirmPassword);
            model.addAttribute("errorMessage", "Your password must be at least 8 characters long and include at least " +
                    "one uppercase letter, one lowercase letter, one number, and one special character.");
            return "resetPasswordFormTemplate";
        }
        if (!validationService.passwordMatch(password, confirmPassword)) {
            model.addAttribute("password", password);
            model.addAttribute("confirmPassword", confirmPassword);
            model.addAttribute("errorMessage", "The passwords do not match");
            return "resetPasswordFormTemplate";
        }
        emailService.sendEmail(principal.getName(), "Password Reset", "Your password has been updated \n\nIf" +
                " you made this change, no further action is required \n\nIf you didn't intend to change your password, " +
                "please reset your password as soon as possible" );
        ResetPasswordToken resetPasswordToken = resetPasswordService.getByToken(token);
        userService.updatePassword(resetPasswordToken.getUserEmail(), passwordEncoder.encode(password));
        resetPasswordService.removeResetPasswordToken(resetPasswordToken);
        return "redirect:/login";
    }
}
