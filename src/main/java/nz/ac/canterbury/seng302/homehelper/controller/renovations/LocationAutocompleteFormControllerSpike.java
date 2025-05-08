package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

// made with help of chatgpt. This is only a spike frontend example.

@Controller
public class LocationAutocompleteFormControllerSpike {

    @Autowired
    private LocationService locationService;

    private String viewbox;

    @GetMapping("/")
    public String index(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            // If there are multiple IPs in X-Forwarded-For, take the first one
            ipAddress = ipAddress.split(",")[0];
        }
        System.out.println(ipAddress);
        viewbox = locationService.getBoundingBoxFromIp(ipAddress);
        return "locationAutocompleteFormSpike";
    }

    @GetMapping("/suggest")
    @ResponseBody
    public List<String> suggest(@RequestParam String q) {
        return locationService.getLocationSuggestions(q, viewbox);
    }
}
