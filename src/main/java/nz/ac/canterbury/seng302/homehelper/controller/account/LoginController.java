package nz.ac.canterbury.seng302.homehelper.controller.account;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    Logger logger = LoggerFactory.getLogger(LoginController.class);
    @GetMapping(value = "/login")
    public String login(@RequestParam(name = "error", required = false) String errorMessage, Model model) {
        logger.info("GET /login");
        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("errorMessage", errorMessage);
        }
        return "login";
    }

    @GetMapping("/logout")
    public String logout(@RequestParam(name = "error", required = false) String error, HttpServletRequest request) {
        request.getSession().invalidate();
        logger.info("GET /logout");
        if (error != null && !error.isEmpty()) {
            return "redirect:./login?error=" + error;
        }
        return "redirect:./login";
    }

}
