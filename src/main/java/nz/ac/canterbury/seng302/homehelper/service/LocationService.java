package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationService {

    private final ValidationService validationService;

    @Autowired
    public LocationService(ValidationService validationService) {
        this.validationService = validationService;
    }

    /**
     * Gets all location errors for a given location.
     * Uses the checks for the individual location components as well as check for if the street address is empty.
     * @param locationInfo the location to check
     * @return A string containing the location errors. The string will be empty if there are no errors present with the location.
     */
    public String locationErrors(List<String> locationInfo) {
        List<String> errors = new ArrayList<>();

        if (!validationService.correctLocationInfo(locationInfo)) {
            errors.add("INVALID-LOCATION");
        }
        errors.addAll(validationService.checkLocation(locationInfo));

        if (!errors.isEmpty()) {
            return (String.join(" ", errors));
        } else {
            return "";
        }
    }

    /**
     * Adds the location error messages to a given model for a html template.
     * @param errorMessages The string containing the error messages.
     * @param model The model that the error messages will be added to.
     */
    public void setLocationErrorMessages(String errorMessages, Model model) {
        if (errorMessages.contains("INVALID-LOCATION")) {
            model.addAttribute("addressErrorMessage", "Location must contain a street address.");
        } else if (errorMessages.contains("ADDRESS")) {
            model.addAttribute("addressErrorMessage", "Street address contains invalid characters.");
        }
        if (errorMessages.contains("SUBURB")) {
            model.addAttribute("suburbErrorMessage", "Suburb contains invalid characters.");
        }
        if (errorMessages.contains("CITY")) {
            model.addAttribute("cityErrorMessage", "City contains invalid characters.");
        }
        if (errorMessages.contains("POSTCODE")) {
            model.addAttribute("postcodeErrorMessage", "Postcode contains invalid characters.");
        }
        if (errorMessages.contains("COUNTRY")) {
            model.addAttribute("countryErrorMessage", "Country contains invalid characters.");
        }
    }
}
