package nz.ac.canterbury.seng302.homehelper.controller.account;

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

/**
 * Controller for the resetting password form
 */
@Controller
public class ResetPasswordFormController {

    Logger logger = LoggerFactory.getLogger(ResetPasswordFormController.class);

    private final ValidationService validationService;
    private final UserService userService;

    @Autowired
    public ResetPasswordFormController(ValidationService validationService, UserService userService) {
        this.validationService = validationService;
        this.userService = userService;
    }

    /**
     * Sets up the form page with empty inputs and no error message
     * @param model representation of data to be used in thymeleaf display
     * @return thymeleaf reset password form template.
     */
    @GetMapping("/ResetPassword")
    public String resetPassword(Model model) {
        logger.info("get /ResetPassword");
        return "resetPasswordFormTemplate";
    }

    @PostMapping("/ResetPassword")
    public String submitReset(@RequestParam(name = "password") String password,
                              @RequestParam(name = "confirmPassword") String confirmPassword,
                              Model model) {
        logger.info("post /ResetPassword");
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
        return "redirect:/login";
    }
}
