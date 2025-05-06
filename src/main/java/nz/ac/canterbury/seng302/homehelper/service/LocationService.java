package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
