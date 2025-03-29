package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Objects;

/**
 * Controller for the renovation record details page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class RenovationDetailsController {
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final RenovationRecordService renovationRecordService;
    private final UserService userService;

    @Autowired
    public RenovationDetailsController(RenovationRecordService renovationRecordService, UserService userService) {
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
    }

    /**
     * Gets the details of the renovation record with the associated ID and name and
     * displays the record's details on the page
     * @param model (map-like) representation of data to be used in thymeleaf display\
     * @param principal the currently authenticated user.
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @return thymeleaf renovationDetailsTemplate
     */
    @GetMapping("/my-renovations/details")
    public String getTemplate(
            @RequestParam(name = "name", required = false) String renoName,
            @RequestParam(name = "id", required = false) long renoId,
            Principal principal,
            Model model) {
        RenovationRecord record = renovationRecordService.getRecordById(renoId);
        record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;
        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }
        logger.info("GET /my-renovations/details?name={}&id={}", renoName, renoId);
        model.addAttribute("renoName", record.getName());
        model.addAttribute("renoId", record.getId());
        model.addAttribute("renoDescription", record.getDescription());
        model.addAttribute("rooms", record.getRooms());
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        String email = principal.getName();
        User user = userService.getUser(email);
        model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
        return "renovationDetailsTemplate";
    }
}