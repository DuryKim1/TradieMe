package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.ResetPasswordToken;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.ResetPasswordService;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.ui.Model;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;


/**
 * Controller for the resetting password form
 */
@Controller
public class ResetPasswordFormController {

    Logger logger = LoggerFactory.getLogger(ResetPasswordFormController.class);

    private final ValidationService validationService;
    private final UserService userService;
    private final ResetPasswordService resetPasswordService;
    private final EmailService emailService;
    private final TaskScheduler taskScheduler;

    @Autowired
    public ResetPasswordFormController(
            ValidationService validationService,
            UserService userService,
            ResetPasswordService resetPasswordService,
            EmailService emailService,
            TaskScheduler taskScheduler) {
        this.validationService = validationService;
        this.userService = userService;
        this.resetPasswordService = resetPasswordService;
        this.emailService = emailService;
        this.taskScheduler = taskScheduler;
    }

    /**
     * Sets up the form page with empty inputs and no error message
     * @param model representation of data to be used in thymeleaf display
     * @return thymeleaf reset password form template.
     */
    @GetMapping("/reset-password")
    public String resetPassword(@RequestParam(name = "token") String token,
                                Model model) {
        logger.info("get /reset-Password");
        if (resetPasswordService.getByToken(token) == null) {
            return "redirect:/login";
        }
        model.addAttribute("token", token);
        return "resetPasswordFormTemplate";
    }

    @PostMapping("/reset-password")
    public String submitReset(@RequestParam(name = "password") String password,
                              @RequestParam(name = "confirmPassword") String confirmPassword,
                              @RequestParam(name = "token") String token,
                              Model model) {
        model.addAttribute("token", token);
        logger.info("post /reset-Password");
        ResetPasswordToken resetPasswordToken = resetPasswordService.getByToken(token);
        String userEmail = resetPasswordToken.getUserEmail();
        User user = userService.getUser(userEmail);
        if (resetPasswordService.getByToken(token) == null) {
            return "redirect:/login";
        }
        if (!validationService.checkPassword(password, user)) {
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
        taskScheduler.schedule(
                () -> emailService.sendResetPasswordSuccessEmail(userEmail),
                Instant.now()
        );
        userService.updateUserPassword(userEmail, password);
        resetPasswordService.removeResetPasswordToken(resetPasswordToken);
        return "redirect:/login";
    }
}
