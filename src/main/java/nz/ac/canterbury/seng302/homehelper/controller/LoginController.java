package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    Logger logger = LoggerFactory.getLogger(LoginController.class);

    /**
     * GETS the login page for the user.
     * @return the login html.
     */
    @GetMapping(value = "/login")
    public String login() {
        logger.info("GET /login");
        return "login";
    }

    /**
     * GETS the login page in the case that there is an error. Gets the errors from the user authentication and displays
     * them as error messages on the screen.
     * @param request the Http server
     * @param model the model containing attributes for the html page.
     * @return the login html.
     */
    @GetMapping(value = "/login-error")
    public String loginError(HttpServletRequest request, Model model) {
        logger.info("GET /login-error");
        HttpSession session = request.getSession(false);
        String errorMessage = null;
        if (session != null) {
            AuthenticationException authException = (AuthenticationException) session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
            if (authException != null) {
                errorMessage = authException.getMessage();
            }
        }
        model.addAttribute("errorMessage", errorMessage);
        return "login";
    }

}
