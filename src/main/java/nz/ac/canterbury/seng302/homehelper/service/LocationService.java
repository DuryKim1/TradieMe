package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LocationService {

    @Value("${locationiq.api.key}") // This won't run with setting the field below to a valid LocationIQ api key
    private String apiKey; //TODO: fix this

    public static void main(String[] args) {
        LocationService locationService = new LocationService();
        for (String location : locationService.getLocationSuggestions("140 ", "132.181.15.57"))
            System.out.println(location);
    }

    public List<String> getLocationSuggestions(String query ,String clientIp) {
        String viewbox = getBoundingBoxFromIp(clientIp);
        String boundedUrl = buildLocationIqUrl(query, viewbox, true);
        try {
            String response;
            try {
                response = fetchResponse(boundedUrl);
            } catch (Exception e) { // No matches in region
                String unboundedUrl = buildLocationIqUrl(query, null, false);
                response = fetchResponse(unboundedUrl);
            }
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            List<String> locationSuggestions = new ArrayList<>();
            for (JsonNode suggestion : root) {
                locationSuggestions.add(suggestion.path("display_name").asText());
            }
            return locationSuggestions;
        } catch (Exception e) { // no matched addresses
            return null;
        }
    }

    private String buildLocationIqUrl(String query, String viewbox, boolean bounded) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl("https://us1.locationiq.com/v1/autocomplete.php")
                .queryParam("key", apiKey)
                .queryParam("q", query)
                .queryParam("format", "json")
                .queryParam("normalizecity", 1)
                .queryParam("limit", 5)
                .queryParam("dedupe", 1)
                .queryParam("addressdetails", 1);
        if (bounded && viewbox != null && !viewbox.isEmpty()) {
            builder.queryParam("bounded", 1)
                    .queryParam("viewbox", viewbox);
        }
        return builder.build().toUriString();
    }

    private String fetchResponse(String url) {
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    private String getBoundingBoxFromIp(String ip) {
        try {
            String geoUrl = "https://ipapi.co/" + ip + "/json/";
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> geoData = restTemplate.getForObject(geoUrl, Map.class);
            double lat = Double.parseDouble(geoData.get("latitude").toString());
            double lon = Double.parseDouble(geoData.get("longitude").toString());
            double offset = 1;
            return String.format("%f,%f,%f,%f", lon - offset, lat - offset, lon + offset, lat + offset);
        } catch (Exception e) {
            System.err.println("IP location lookup failed, using fallback.");
            // Fallback to Christchurch bounding box
            double lat = -43.5321;
            double lon = 172.6362;
            double offset = 1;
            return String.format("%f,%f,%f,%f", lon - offset, lat - offset, lon + offset, lat + offset);
        }
    }
}