package nz.ac.canterbury.seng302.homehelper.controller.account;

import org.springframework.ui.Model;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ForgotPasswordEmailFormController {
    Logger logger = LoggerFactory.getLogger(ForgotPasswordEmailFormController.class);

    ValidationService validationService;

    @Autowired
    public ForgotPasswordEmailFormController(ValidationService validationService) {
        this.validationService = validationService;
    }

    /***
     * Sets up the page for entering email to reset password
     * @param model representation of data which will be displayed
     * @return thymeleaf forgot password form
     */
    @GetMapping("/forgotPassword")
    public String getTemplate(Model model) {
        logger.info("GET /forgotPassword");
        return "forgotPasswordEmailTemplate";
    }

    /***
     * Checks if the email entered is valid
     * @param email The email which is entered by the user into the form
     * @param model representation of data which will be displayed
     * @return thymeleaf forgot password form
     */
    @PostMapping("/forgotPassword")
    public String sendEmail(@RequestParam(name = "email") String email,
                            Model model) {
        logger.info("POST /forgotPassword");
        if (!validationService.checkEmailForm(email)) {
            model.addAttribute("email", email);
            model.addAttribute("errorMessage", "Email address must be in the form 'jane@doe.nz'");
            return "forgotPasswordEmailTemplate";
        }
        model.addAttribute("confirmationMessage", "An email was sent to the address if it was recognised");
        return "forgotPasswordEmailTemplate";
    }

}

