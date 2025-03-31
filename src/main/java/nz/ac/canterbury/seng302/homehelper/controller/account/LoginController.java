package nz.ac.canterbury.seng302.homehelper.controller.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    Logger logger = LoggerFactory.getLogger(LoginController.class);
    @GetMapping(value = "/login")
    public String login(Model model) {
        logger.info("GET /login");
        return "login";
    }

    @PostMapping(value = "/login")
    public String loggedIn(Model model) {
        logger.info("POST /login");
        return "redirect:/home";
    }
}
