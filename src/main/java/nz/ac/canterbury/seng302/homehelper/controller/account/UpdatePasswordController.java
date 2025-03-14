package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;


@Controller
public class UpdatePasswordController {

    Logger logger = LoggerFactory.getLogger(UpdatePasswordController.class);

    private final ValidationService validationService;
    private final UserService userService;

    @Autowired
    public UpdatePasswordController(UserService userService, ValidationService validationService) {
        this.userService = userService;
        this.validationService = validationService;
    }


    @GetMapping("/update-password")
    public String updatePassword(@RequestParam(name="errorMessage", required = false) String errorMessage, Model model)
    {
        logger.info("GET /update-password");
        model.addAttribute("errorMessage", errorMessage);
        return "updatePasswordTemplate";
    }

    @PostMapping("/update-password")
    public String submitUpdatePassword(@RequestParam(name="currentPassword") String currentPassword,
                                     @RequestParam(name="newPassword") String newPassword,
                                     @RequestParam(name="confirmPassword") String confirmPassword,
                                     Model model, Principal principal, HttpServletRequest request) {
        logger.info("POST /update-password");
        User currentUser = userService.getUser(principal.getName());
        if (!BCrypt.checkpw(currentPassword, currentUser.getPassword())) {
            model.addAttribute("errorMessage", "Your old password is incorrect");
        } else if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "The new passwords do not match");
        } else if (!validationService.checkPassword(newPassword)) {
            model.addAttribute("errorMessage", "Your password must be at least 8 characters long " +
                    "and include at least one uppercase letter," +
                    " one lowercase letter, one number, and one special character.");
        } else {
            //TODO: Add the update to the user database.
            return "redirect:./profile";
        }
        return "updatePasswordTemplate";
    }
}
