package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.entity.dto.MapPosition;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Service class to handle requesting location from Nominatim Geolocation API
 * @author Morgan English
 */
@Service
public class GeolocatorService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Runs a query with the address given and finds the most applicable lat, lng co-ordinates
     *
     * @param address address to find lat, lng for
     */
    public MapPosition queryAddress(String address) {
        String logMessage = String.format("Requesting geolocation from Nominatim for address: %s, New Zealand", address);
        System.out.println(logMessage);
        address = address.replace(' ', '+');
        String url = "https://nominatim.openstreetmap.org/search?q=" + address + ",+New+Zealand&format=json";
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode results = objectMapper.readTree(response.body());
            if (results.isArray() && results.size() > 0) {
                JsonNode bestResult = results.get(0);
                double lat = bestResult.get("lat").asDouble();
                double lng = bestResult.get("lon").asDouble();
                return new MapPosition(lat, lng);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            Thread.currentThread().interrupt();
            }
            return new MapPosition(0d, 0d);
        }
    }

