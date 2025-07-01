package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.LocationQuery;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.service.LocationQueryService;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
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

import java.util.Arrays;
import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/***
 * Controller for the add/edit renovation form
 */
@Controller
public class RenovationFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;
    private final LocationService locationService;
    private final LocationQueryService locationQueryService;

    @Autowired
    public RenovationFormController(RenovationRecordService renovationRecordService, LocationService locationService,
                                    LocationQueryService locationQueryService) {
        this.renovationRecordService = renovationRecordService;
        this.locationService = locationService;
        this.locationQueryService = locationQueryService;
    }

    /**
     * Gets the form for creating a new renovation record
     * @param displayRooms rooms list displayed on the page
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param request HttpServletRequest used to get previous page
     * @return thymeleaf renovationForm
     */
    @GetMapping("/my-renovations/create-renovation")
    public String getCreateRenovationRecordForm(
            @RequestParam(name = "displayRooms", defaultValue = "") String displayRooms,
            Model model,
            HttpServletRequest request, HttpSession session) {
        logger.info("GET /my-renovations/create-renovation");

        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            ipAddress = ipAddress.split(",")[0];
        }
        LocationQuery query = new LocationQuery("", locationQueryService.getBoundingBoxFromIp(ipAddress), null);
        session.setAttribute("locationQuery", query);

        model.addAttribute("renoName", "");
        model.addAttribute("renoDescription", "");
        model.addAttribute("streetAddress", "");
        model.addAttribute("suburb", "");
        model.addAttribute("city", "");
        model.addAttribute("postcode", "");
        model.addAttribute("country", "");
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
     * @param streetAddress Street address entered in the form
     * @param suburb Suburb entered in the form
     * @param city City entered in the form
     * @param postcode Postcode entered in the form
     * @param country Country entered in the form
     * @param prevPage Page that the user was on before trying to add a record
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @PostMapping("/my-renovations/create-renovation")
    public String attemptAddRenovationRecord(
            @RequestParam(name = "title") String title,
            @RequestParam(name = "description") String description,
            @RequestParam(name = "rooms") String rooms,
            @RequestParam(name = "streetAddress") String streetAddress,
            @RequestParam(name = "suburb") String suburb,
            @RequestParam(name = "city") String city,
            @RequestParam(name = "postcode") String postcode,
            @RequestParam(name = "country") String country,
            @RequestParam(name = "prevPage") String prevPage,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/create-renovation");

        String roomsDecoded = StringEscapeUtils.unescapeHtml4(rooms); //ChatGpt code
        String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
        List<String> roomNamesList = Arrays.stream(roomsString.split("`"))
                    .filter(room -> !room.isBlank())
                    .toList();
        List<Room> roomsList = roomNamesList.stream().map(Room::new).toList();

        try {
            RenovationRecord record = new RenovationRecord(title, description, roomsList, principal.getName());
            List<String> locationInfo = renovationRecordService.setEmptyLocationsToNull(
                    List.of(streetAddress, suburb, city, postcode, country));
            renovationRecordService.validateRenovationRecord(record, title, description, roomsList, locationInfo,
                    principal.getName(), false);

            renovationRecordService.setRenovationRecordLocation(record, locationInfo);
            renovationRecordService.addRenovationRecord(record);

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId();
        } catch (IllegalArgumentException | URISyntaxException e) {
            logger.error("Form submission error {}", e.getMessage());
            model.addAttribute("renoName", title);
            model.addAttribute("renoDescription", description);
            model.addAttribute("streetAddress", streetAddress);
            model.addAttribute("suburb", suburb);
            model.addAttribute("city", city);
            model.addAttribute("postcode", postcode);
            model.addAttribute("country", country);
            model.addAttribute("renoRooms", "[" + String.join("`", roomNamesList) + "]");
            model.addAttribute("descLen", description.codePointCount(0, description.length()) + "/512");
            model.addAttribute("prevPage", prevPage);

            setErrorMessages(model, e.getMessage());

            return "renovationForm";
        }
    }

    /**
     * Gets the details of a renovation record and displays them in the input fields of an edit form
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @param principal the currently authenticated user.
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param request HttpServletRequest used to get previous page
     * @return thymeleaf renovationForm
     */
    @GetMapping("/my-renovations/edit-renovation")
    public String getEditRenovationRecordForm(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "search", required = false) String search,
            Principal principal,
            Model model,
            HttpServletRequest request,
            HttpSession session) {
        logger.info("GET /my-renovations/edit-renovation");

        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            ipAddress = ipAddress.split(",")[0];
        }
        LocationQuery query = new LocationQuery("", locationQueryService.getBoundingBoxFromIp(ipAddress), null);
        session.setAttribute("locationQuery", query);

        try {
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;

            model.addAttribute("searched", search.split("-", 2)[0]);
            model.addAttribute("search", ((Objects.equals(search.split("-", 2)[1], "null"))) ? "" : search.split("-", 2)[1]);
            model.addAttribute("renoName", renoName);
            model.addAttribute("oldName", renoName);
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoDescription", record.getDescription());
            model.addAttribute("streetAddress", record.getStreetAddress());
            model.addAttribute("suburb", record.getSuburb());
            model.addAttribute("city", record.getCity());
            model.addAttribute("postcode", record.getPostcode());
            model.addAttribute("country", record.getCountry());
            model.addAttribute("renoRooms", "["+String.join("`", record.getRooms().stream().map(Room::getName).toList())+"]");
            model.addAttribute("mode", "edit");
            model.addAttribute("prevPage", request.getHeader("Referer"));
            model.addAttribute("descLen", record.getDescription().codePointCount(0, record.getDescription().length())+"/512");

            return "renovationForm";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Attempts to edit the record and redirect to the record details page.
     * @param title new title to be validated
     * @param description new description to be validated
     * @param streetAddress Street address entered in the form
     * @param suburb Suburb entered in the form
     * @param city City entered in the form
     * @param postcode Postcode entered in the form
     * @param country Country entered in the form
     * @param rooms new rooms list to be validated
     * @param oldTitle old title of record so we can find the record
     * @param prevPage page that the user was on before trying to edit
     * @param renoId id of the record so we can find the record
     * @param renoName link name request
     * @param search search information
     * @param principal current authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationForm
     */
    @PostMapping("/my-renovations/edit-renovation")
    public String attemptEditRenovationRecord(
            @RequestParam(name = "title") String title,
            @RequestParam(name = "description") String description,
            @RequestParam(name = "streetAddress") String streetAddress,
            @RequestParam(name = "suburb") String suburb,
            @RequestParam(name = "city") String city,
            @RequestParam(name = "postcode") String postcode,
            @RequestParam(name = "country") String country,
            @RequestParam(name = "rooms") String rooms,
            @RequestParam(name = "oldName") String oldTitle,
            @RequestParam(name = "prevPage") String prevPage,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "search") String search,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/edit-renovation");

        List<String> roomNamesList = null;
        try {
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = record.authenticatePage(renoName, renoId, principal.getName()) ? record : null;

            String roomsDecoded = StringEscapeUtils.unescapeHtml4(rooms); //ChatGpt code
            String roomsString = roomsDecoded.replaceAll("^\"|\"$", "").trim(); //Chatgpt code
            roomNamesList = Arrays.stream(roomsString.split("`"))
                    .filter(room -> !room.isBlank())
                    .collect(Collectors.toList());
            List<Room> roomsList = roomNamesList.stream().map(Room::new).toList();

            List<String> locationInfo = renovationRecordService.setEmptyLocationsToNull(
                    List.of(streetAddress, suburb, city, postcode, country));
            renovationRecordService.validateRenovationRecord(record, title, description, roomsList, locationInfo,
                    principal.getName(), true);

            renovationRecordService.setRenovationRecordLocation(record, locationInfo);
            renovationRecordService.editRenovationRecord(record, title, description, roomsList);

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId() + "&search=" + search;
        } catch (IllegalArgumentException | URISyntaxException e) {
            logger.error("Edit form submission error {}", e.getMessage());

            model.addAttribute("search", search);
            model.addAttribute("renoName", title);
            model.addAttribute("oldName", oldTitle);
            model.addAttribute("renoId", renoId);
            model.addAttribute("renoDescription", description);
            model.addAttribute("streetAddress", streetAddress);
            model.addAttribute("suburb", suburb);
            model.addAttribute("city", city);
            model.addAttribute("postcode", postcode);
            model.addAttribute("country", country);
            model.addAttribute("renoRooms", "["+String.join("`", roomNamesList)+"]");
            model.addAttribute("mode", "edit");
            model.addAttribute("descLen", description.codePointCount(0, description.length())+"/512");
            model.addAttribute("prevPage", prevPage);

            setErrorMessages(model, e.getMessage());

            return "renovationForm";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    private void setErrorMessages(Model model, String allErrorMessages) {
        List<String> errorMessages = renovationRecordService.getErrorMessages(allErrorMessages);
        model.addAttribute("renovationTitleErrorMessage", errorMessages.get(0));
        model.addAttribute("renovationDescriptionErrorMessage", errorMessages.get(1));
        model.addAttribute("renovationRoomErrorMessage", errorMessages.get(2));

        locationService.setLocationErrorMessages(allErrorMessages, model);
    }
}
