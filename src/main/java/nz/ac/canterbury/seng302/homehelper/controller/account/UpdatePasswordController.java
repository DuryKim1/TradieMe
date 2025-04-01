package nz.ac.canterbury.seng302.homehelper.controller.account;


import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.Instant;


@Controller
public class UpdatePasswordController {

    Logger logger = LoggerFactory.getLogger(UpdatePasswordController.class);

    private final ValidationService validationService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final TaskScheduler taskScheduler;

    @Autowired
    public UpdatePasswordController(UserService userService,
                                    ValidationService validationService,
                                    PasswordEncoder passwordEncoder,
                                    EmailService emailService,
                                    TaskScheduler taskScheduler) {
        this.userService = userService;
        this.validationService = validationService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.taskScheduler = taskScheduler;
    }

    /**
     * Gets the update-password request and loads the updatePasswordTemplate form for the user.
     * Handles displaying the update password page for the user.
     * @param errorMessage the message for if a user did not meet the validation checks on creating a new password.
     * @param model the attributes to be displayed on the page.
     * @return the thymeleaf updatePasswordTemplate page.
     */
    @GetMapping("/update-password")
    public String updatePassword(@RequestParam(name="errorMessage", required = false) String errorMessage, Model model)
    {
        logger.info("GET /update-password");
        model.addAttribute("errorMessage", errorMessage);
        return "updatePasswordTemplate";
    }

    /**
     * Submits the user's updated password details. Performs checks to check the current password of the user, the confirmation
     * password matches, and the strength of the new password. Then if the checks fail sends an error message, if the checks
     * succeed then it updates the password.
     * @param currentPassword the user's current password.
     * @param newPassword the user's desired new password.
     * @param confirmPassword confirmation of the new password.
     * @param model the attributes to be displayed to the user, contains the error messages.
     * @param principal the current user.
     * @return the updatePasswordTemplate if checks fail or redirect to "/profile" if they pass.
     */
    @PostMapping("/update-password")
    public String submitUpdatePassword(@RequestParam(name="currentPassword") String currentPassword,
                                     @RequestParam(name="newPassword") String newPassword,
                                     @RequestParam(name="confirmPassword") String confirmPassword,
                                     Model model, Principal principal) {
        logger.info("POST /update-password");
        User currentUser = userService.getUser(principal.getName());
        if (!passwordEncoder.matches(currentPassword, currentUser.getPassword())) {
            model.addAttribute("errorMessage", "Your old password is incorrect");
        } else if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "The new passwords do not match");
        } else if (!validationService.checkPassword(newPassword, currentUser)) {
            model.addAttribute("errorMessage", "Your password must be at least 8 characters long " +
                    "and include at least one uppercase letter," +
                    " one lowercase letter, one number, and one special character.");
        } else {
            userService.updateUserPassword(principal.getName(), newPassword);
            taskScheduler.schedule(
                    () -> emailService.sendConfirmUpdatedPasswordEmail(principal.getName(), currentUser),
                    Instant.now()
            );
            return "redirect:./profile";
        }
        return "updatePasswordTemplate";
    }
}
