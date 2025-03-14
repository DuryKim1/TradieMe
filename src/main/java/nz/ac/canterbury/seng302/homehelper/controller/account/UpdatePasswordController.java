package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class UpdatePasswordController {

    Logger logger = LoggerFactory.getLogger(UpdatePasswordController.class);

    @GetMapping("/update-password")
    public String updatePassword(@RequestParam(name="errorMessage", required = false) String errorMessage, Model model)
    {
        logger.info("GET /update-password");
        model.addAttribute("errorMessage", errorMessage);
        return "updatePasswordTemplate";
    }

    @PostMapping("/update-password")
    public void submitUpdatePassword(@RequestParam(name="currentPassword") String currentPassword,
                                     @RequestParam(name="newPassword") String newPassword,
                                     @RequestParam(name="confirmPassword") String confirmPassword,
                                     Model model, HttpServletRequest request) {
        logger.info("POST /update-password");
    }
}
