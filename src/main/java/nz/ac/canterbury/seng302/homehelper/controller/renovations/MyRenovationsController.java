package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Objects;

/**
 * Controller for My Renovations page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class MyRenovationsController {
    private final UserService userService;
    Logger logger = LoggerFactory.getLogger(MyRenovationsController.class);

    private final RenovationRecordService renovationRecordService;

    @Autowired
    public MyRenovationsController(RenovationRecordService renovationRecordService, UserService userService) {
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    /**
     * Gets all renovation records in database storage to be displayed
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf myRenovationsTemplate
     */
    @GetMapping("/my-renovations")
    public String showRenovationRecords(
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations");
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        String email = principal.getName();
        User user = userService.getUser(email);
        if (user.getProfilePicture() != null) {
            model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        }
        model.addAttribute("loggedIn", principal != null);
        return "myRenovationsTemplate";
    }

    /**
     * Posts the record ID of a record chosen for deletion and deletes the record
     * @param recordId ID of record wanting to be deleted
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf myRenovationsTemplate
     */
    @PostMapping("/my-renovations")
    public String deleteRenovationRecord(
            @RequestParam(name = "recordId") Long recordId,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations");
        renovationRecordService.deleteRenovationRecord(recordId);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        return "myRenovationsTemplate";
    }
}
