package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.LocationQuery;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

/**
 * Service class for Location Querys.
 * This class interacts with LocationIQ API and IP API
 */
@Service
public class LocationQueryService {

    private final Queue<LocationQuery> queryQueue = new LinkedList<>();

    @Value("${location_iq.api.key}")
    private String apiKey;

    /**
     * Uses the LocationIQ API to gather a max of 5 location suggestions
     * @param query string query to make suggestions for
     * @param viewbox region of query
     * @return a list of strings that are suggestions.
     */
    public List<String> getLocationSuggestions(String query, String viewbox) {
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

    /**
     * Puts a users query at the back of the queue
     * @param query query containing users region and latest query
     */
    public void enqueueQuery(LocationQuery query) {
        queryQueue.remove(query);
        queryQueue.add(query);
    }

    /**
     * updates the query queue. this runs at fixed rate of 1 query per
     * second.
     */
    @Scheduled(fixedRate = 1000)
    public void updateQueue() {
        LocationQuery query = queryQueue.poll();
        if (query != null) {
            query.setSuggestions(getLocationSuggestions(query.getQuery(), query.getViewbox()));
        }
    }

    /**
     * Location IQ gatherer. This directly interacts with locationIQ. this function is
     * very gorey.
     * @param query string to make autocomplete suggestions fort.
     * @param viewbox region to bound by.
     * @param bounded should the query be location bounded.
     * @return the suggestions.
     */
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

    /**
     * used to create a rest template that interacts with an api
     * @param url the link/url of api used.
     * @return a rest template.
     */
    private String fetchResponse(String url) {
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    /**
     * Uses the users Ip to get their region. This is used to make localized suggestions.
     * @param ip the users ip. this will be used to find their location.
     * @return string that represents a box of lat lon coordinates
     */
    public String getBoundingBoxFromIp(String ip) {
        try {
            String geoUrl = "https://ipapi.co/" + ip + "/json/";
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> geoData = restTemplate.getForObject(geoUrl, Map.class);
            double lat = Double.parseDouble(geoData.get("latitude").toString());
            double lon = Double.parseDouble(geoData.get("longitude").toString());
            double offset = 1;
            return String.format("%f,%f,%f,%f", lon - offset, lat - offset, lon + offset, lat + offset);
        } catch (Exception e) {
            // Fallback to Christchurch bounding box
            double lat = -43.5321;
            double lon = 172.6362;
            double offset = 1;
            return String.format("%f,%f,%f,%f", lon - offset, lat - offset, lon + offset, lat + offset);
        }
    }
}