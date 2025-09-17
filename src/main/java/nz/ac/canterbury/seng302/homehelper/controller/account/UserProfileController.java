package nz.ac.canterbury.seng302.homehelper.controller.account;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.dto.MapPosition;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
        String email = principal.getName();
        User viewingUser = userService.getUser(email);
        User profileUser = userService.getUserById(userId);

        if (profileUser == viewingUser) {
            model.addAttribute("ownProfile", true);
        } else {
            model.addAttribute("ownProfile", false);
        }
        model.addAttribute("profileUser", profileUser);
        if (profileUser.getProfilePicture() != null) {
            model.addAttribute("profileUserImage", "/profileImages/" + profileUser.getProfilePicture());
        }

        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(email));
        model.addAttribute("user", viewingUser);
        if (viewingUser.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + viewingUser.getProfilePicture());
        }

        return "userProfileTemplate";
    }

    /**
     *
     * @param model data used to verify user and send them back to profile when 'back' button pressed
     * @return the map html
     */
    @GetMapping("/map")
    public String showMap(@RequestParam(name = "userId", required = false) Long userId, Model model) {
        logger.info("GET /map");
        model.addAttribute("userId", userId);
        return "mapTemplate";
    }

    @PostMapping("/addMarker")
    public String addMarker(@RequestBody MapPosition latlng) {
        logger.info("POST /addMarker");
        double lat = latlng.lat;
        double lng = latlng.lng;
        return String.format("Clicked position: lat=%f, lng=%f", lat, lng);
    }
}
