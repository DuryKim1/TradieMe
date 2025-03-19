package nz.ac.canterbury.seng302.homehelper.controller.account;

import ch.qos.logback.core.model.Model;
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

    @GetMapping("/resetPassword")
    public String resetPassword(Model model) {
        logger.info("get /resetPassword");
        return "resetPasswordFormTemplate";
    }

    @PostMapping("/resetPassword")
    public String submitReset(@RequestParam(name = "password") String password,
                              @RequestParam(name = "confirmPassword") String confirmPassword,
                              Model model) {
        logger.info("post /resetPassword");
        try {
        } catch (IllegalArgumentException e) {
            return "resetPasswordFormTemplate";
        }
        return "login";
    }
}
