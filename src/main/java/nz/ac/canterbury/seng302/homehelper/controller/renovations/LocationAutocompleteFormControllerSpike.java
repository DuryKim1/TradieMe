package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.entity.LocationQuery;
import nz.ac.canterbury.seng302.homehelper.service.LocationQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

// made with help of chatgpt. This is only a spike frontend example.

@Controller
public class LocationAutocompleteFormControllerSpike {

    Logger logger = LoggerFactory.getLogger(CustomAuthenticationProvider.class);

    @Autowired
    private LocationQueryService locationQueryService;

    @GetMapping("/")
    public String index(HttpServletRequest request, HttpSession session) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        } else {
            // If there are multiple IPs in X-Forwarded-For, take the first one
            ipAddress = ipAddress.split(",")[0];
        }
        LocationQuery query = new LocationQuery("", locationQueryService.getBoundingBoxFromIp(ipAddress), null);
        session.setAttribute("locationQuery", query);
        return "locationAutocompleteFormSpike";
    }

    @GetMapping("/suggest")
    @ResponseBody
    public List<String> suggest(@RequestParam String q, HttpSession session) {
        LocationQuery locationQuery = (LocationQuery) session.getAttribute("locationQuery");
        if (locationQuery == null) {
            return List.of(); // or reinitialize based on default
        }
        if (q != locationQuery.getQuery()) {
            locationQuery.setQuery(q);
            locationQueryService.enqueueQuery(locationQuery);
        }
        return locationQuery.getSuggestions();
    }
}
