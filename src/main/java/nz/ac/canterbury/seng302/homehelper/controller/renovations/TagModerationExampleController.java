package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import nz.ac.canterbury.seng302.homehelper.service.ModerationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;

/**
 * Controller for example of how tag moderation will be implemented
 */
@Controller
public class TagModerationExampleController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final ModerationService moderationService;

    @Autowired
    public TagModerationExampleController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    /**
     * Loads tag moderation example page
     * @return The tag moderation template
     */
    @GetMapping("/moderate-tag")
    public String moderateTag() {
        logger.info("GET /registration-form");
        return "tagModerationExample";
    }

    /**
     * Returns a message to the user about if their given tag contains profanity when the add button is pressed
     * @param tag A string of the tag the user wants to create
     * @param model the attributes to be displayed to the user, contains the error messages.
     * @return The tag moderation template
     */
    @PostMapping("/moderate-tag")
    public String moderateTagPost(@RequestParam(name = "tag") String tag,
                                  Model model) throws IOException {
        logger.info("POST /registration-form");
        try {
            if (moderationService.getProfanityScore(tag) > 0.5) {
                model.addAttribute("tag", tag);
                model.addAttribute("message", "Tags cannot contain profanity");
            } else if (moderationService.getProfanityScore(tag) == -1) {
                model.addAttribute("message", "Tag added successfully");
            }
        } catch (IOException | IllegalArgumentException e) {
            model.addAttribute("tag", tag);
            model.addAttribute("message", e.getMessage());
            return "tagModerationExample";
        }
        return "tagModerationExample";
    }

}
