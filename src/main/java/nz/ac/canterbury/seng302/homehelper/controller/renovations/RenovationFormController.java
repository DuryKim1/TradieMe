package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.net.URISyntaxException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/***
 * Controller for the renovation form
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class RenovationFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;

    @Autowired
    public RenovationFormController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
    }

    /**
     * Gets the form for creating a new renovation record
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @GetMapping("/CreateRenovation")
    public String getTemplate(@RequestParam(name = "displayRooms", required = false, defaultValue = "") String displayRooms,
                              @RequestParam(name = "errorMessage", defaultValue = "") String errorMessage,
                              Model model, HttpServletRequest request) {
        logger.info("GET /CreateRenovation");
        model.addAttribute("displayRooms", displayRooms.trim());
        model.addAttribute("descLen", "0/512");
        model.addAttribute("prevPage", request.getHeader("Referer"));
        return "renovationForm";
    }

    /**
     * Posts the title, description, and list of rooms entered in the form and
     * creates a new renovation record using them
     * @param title Title entered in the form
     * @param description Description entered in the form
     * @param rooms List of rooms entered in the form
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @PostMapping("/CreateRenovation")
    public String addRenovation(@RequestParam(name = "title") String title,
                                @RequestParam(name = "description") String description,
                                @RequestParam(name = "rooms") String rooms,
                                @RequestParam(name = "prevPage") String prevPage,
                                Model model) {
        logger.info("POST /CreateRenovation");

        String roomsDecoded = StringEscapeUtils.unescapeHtml4(rooms); //ChatGpt code
        String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
        List<String> roomNamesList = new ArrayList<>(Arrays.asList(roomsString.split("`")));
        List<Room> roomsList = roomNamesList.stream().map(Room::new).toList();

        try {
            RenovationRecord record = new RenovationRecord(title, description.trim());
            record.setRooms(roomsList);
            renovationRecordService.addRenovationRecord(record);
            return "redirect:/my-renovations/details?name="+new URI(null, null, record.getName(), null).toASCIIString()+"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException e) {
            logger.error("Form submission error " + e.getMessage());
            model.addAttribute("renoName", title);
            model.addAttribute("renoDescription", description);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            model.addAttribute("renoRooms", "[" + String.join("`", roomNamesList) + "]");
            model.addAttribute("descLen", description.length() + "/512");
            model.addAttribute("prevPage", prevPage);
            return "renovationForm";
        }
    }

    /**
     * Posts the details entered into the edit renovation record form
     * and uses them to change a renovation records details
     * @param title Title entered in the form
     * @param description Description entered in the form
     * @param rooms List of rooms entered in the form
     * @param oldTitle
     * @param prevPage URL of the previous page the user was on
     * @param renoId ID of the renovation record
     * @param renoName Name of the renovation record
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @PostMapping("/my-renovations/edit")
    public String postEditRenovation(@RequestParam(name = "title") String title,
                                @RequestParam(name = "description") String description,
                                @RequestParam(name = "rooms") String rooms,
                                @RequestParam(name = "oldName") String oldTitle,
                                @RequestParam(name = "prevPage") String prevPage,
                                @RequestParam(name = "id", required = false) long renoId,
                                @RequestParam(name = "name", required = false) String renoName,
                                Model model) {
        RenovationRecord foundRecord = renovationRecordService.getRenovationRecords()
                .stream()
                .filter(r -> (r.getName().equals(renoName))&&(r.getId().equals(renoId)))
                .findFirst()
                .orElse(null);
        if (foundRecord == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }

        String roomsDecoded = StringEscapeUtils.unescapeHtml4(rooms); //ChatGpt code
        String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim();//Chatgpt code
        List<String> roomNamesList = new ArrayList<>(Arrays.asList(roomsString.split("`")));
        List<Room> roomsList;
        if (roomNamesList.contains("")) {
            roomsList = List.of();
        } else {
            roomsList = roomNamesList.stream().map(Room::new).toList();
        }

        logger.info("POST /my-renovations/edit?name={renoName}&id={renoId}");
        try {
            RenovationRecord record = renovationRecordService.getRenovationRecords()
                    .stream()
                    .filter(r -> (r.getId().equals(renoId)))
                    .findFirst()
                    .orElse(null);
            if (record == null) {
                return "redirect:/"+prevPage;
            }

            renovationRecordService.editRenovationRecord(record, title, description, roomsList);

            return "redirect:/my-renovations/details?name="+new URI(null, null, record.getName(), null).toASCIIString()+"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException e) {
            logger.error("Form submission error " + e.getMessage());
            model.addAttribute("renoName", title);
            model.addAttribute("oldName", oldTitle);
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoDescription", description);
            model.addAttribute("renoRooms", "["+String.join("`", roomNamesList)+"]");
            model.addAttribute("mode", "edit");
            model.addAttribute("descLen", description.length()+"/512");
            model.addAttribute("prevPage", prevPage);
            model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            return "renovationForm";
        }
    }

    /**
     * Gets the details of a renovation record and displays them in the input fields of an edit form
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @GetMapping("/my-renovations/edit")
    public String getEditRenovation(@RequestParam(name = "id", required = false) long renoId,
                                    @RequestParam(name = "name", required = false) String renoName,
                                    Model model,
                                    HttpServletRequest request) {
        RenovationRecord record = renovationRecordService.getRenovationRecords()
                .stream()
                .filter(r -> (r.getName().equals(renoName))&&(r.getId().equals(renoId)))
                .findFirst()
                .orElse(null);
        if (record == null) {
            logger.warn("Page is null for user error;");
            return "error";
        }
        logger.info("GET /my-renovations/edit?name="+renoName+"&id="+renoId);
        model.addAttribute("renoName", renoName);
        model.addAttribute("oldName", renoName);
        model.addAttribute("renoId", renoId);
        model.addAttribute("renoDescription", record.getDescription());
        model.addAttribute("renoRooms", "["+String.join("`", record.getRooms().stream().map(Room::getName).toList())+"]");
        model.addAttribute("mode", "edit");
        model.addAttribute("prevPage", request.getHeader("Referer"));
        model.addAttribute("descLen", record.getDescription().length()+"/512");
        return "renovationForm";
    }
}
