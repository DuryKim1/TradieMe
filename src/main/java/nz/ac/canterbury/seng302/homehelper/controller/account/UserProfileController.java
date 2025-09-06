package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class UserProfileController {
    Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserService userService;
    private final RenovationRecordService renovationRecordService;

    @Autowired
    public UserProfileController(UserService userService, RenovationRecordService renovationRecordService) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
    }

    /**
     * Gets the thymeleaf page for the /profile page of the website.
     * @param principal the currently authenticated user.
     * @param model the representation of data to be used in thymeleaf display
     * @return the userProfile html.
     */
    @GetMapping(value = "/profile")
    public String profile(@RequestParam(name = "userId", required = false) Long userId,
                          Principal principal, Model model) {
        logger.info("GET /profile");
        User user;
        if (userId != null) {
            user = userService.getUserById(userId);
            model.addAttribute("usersProfile", false);
        } else {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            user = userService.getUser(email);
            model.addAttribute("usersProfile", true);
        }

        model.addAttribute("email", user.getEmail());
        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("streetAddress", user.getStreetAddress());
        model.addAttribute("suburb", user.getSuburb());
        model.addAttribute("city", user.getCity());
        model.addAttribute("postcode", user.getPostcode());
        model.addAttribute("country", user.getCountry());
        model.addAttribute("creationDate", user.getCreatedTimestamp());
        model.addAttribute("loggedIn", principal != null);
        if (principal != null) {
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        }


        if (user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        }
        model.addAttribute("loggedIn", principal != null);
        return "userProfileTemplate";
    }
}
