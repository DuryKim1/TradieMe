package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class CustomiseHomePageController {
    private final UserService userService;
    private final RenovationRecordService renovationRecordService;

    @Autowired
    public CustomiseHomePageController(UserService userService, RenovationRecordService renovationRecordService) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
    }

    @GetMapping("/customise-widgets")
    public String customiseWidgets(Model model, Principal principal) {
        User user = userService.getUser(principal.getName());
        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("user", user);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
        return "customiseWidgetsTemplate";
    }
}
