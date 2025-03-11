package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for My Renovations page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class MyRenovationsController {
    Logger logger = LoggerFactory.getLogger(MyRenovationsController.class);

    private final RenovationRecordService renovationRecordService;

    @Autowired
    public MyRenovationsController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
    }

    /**
     * Gets all renovation records in database storage to be displayed
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf myRenovationsTemplate
     */
    @GetMapping("/my-renovations")
    public String showRenovationRecords(Model model) {
        logger.info("GET /my-renovations");
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecords());
        return "myRenovationsTemplate";
    }

    /**
     * Posts the record ID of a record chosen for deletion and deletes the record
     * @param recordId ID of record wanting to be deleted
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf myRenovationsTemplate
     */
    @PostMapping("/my-renovations")
    public String deleteRenovationRecord(@RequestParam(name = "recordId") Long recordId,
                                         Model model) {
        logger.info("POST /my-renovations");
        renovationRecordService.deleteRenovationRecord(recordId);
        model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecords());
        return "myRenovationsTemplate";
    }
}
