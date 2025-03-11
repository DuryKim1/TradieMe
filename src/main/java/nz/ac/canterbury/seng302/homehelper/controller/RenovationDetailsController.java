package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for the renovation record details page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class RenovationDetailsController {
    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final RenovationRecordService renovationRecordService;

    public RenovationDetailsController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
    }

    /**
     * Gets the details of the renovation record with the associated ID and name and
     * displays the record's details on the page
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @return thymeleaf renovationDetailsTemplate
     */
    @GetMapping("/my-renovations/details")
    public String getTemplate(@RequestParam(name = "name", required = false) String renoName, @RequestParam(name = "id", required = false) long renoId, Model model) {
        RenovationRecord record = renovationRecordService.getRenovationRecords().stream().filter(r -> (r.getName().equals(renoName))&&(r.getId().equals(renoId))).findFirst().orElse(null);
        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }
        logger.info("GET /my-renovations/details?name="+renoName+"&id="+renoId);
        model.addAttribute("renoName", record.getName());
        model.addAttribute("renoId", record.getId());
        model.addAttribute("renoDescription", record.getDescription());
        model.addAttribute("rooms", record.getRooms());
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecords());
        return "renovationDetailsTemplate";
    }
}