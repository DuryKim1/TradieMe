package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.PerspectiveApiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.*;

@Service
public class ModerationService {

    private final PerspectiveApiConfig config;

    private final Object lock = new Object();
    private long lastQueryTime = 0;
    private static final long MIN_INTERVAL = 1000;

    @Autowired
    public ModerationService(PerspectiveApiConfig config) {
        this.config = config;
    }


    public double getProfanityScore(String text) throws IOException {
        synchronized (lock) {
            long now = System.currentTimeMillis();
            long timeSinceLastQuery = now - lastQueryTime;

            if (timeSinceLastQuery < MIN_INTERVAL) {
                try {
                    Thread.sleep(MIN_INTERVAL - timeSinceLastQuery);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            lastQueryTime = System.currentTimeMillis();
        }

        String url = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + config.getApiKey();
        String jsonInput = """
        {
        "comment": {"text": "%s"},
        "requestedAttributes": {"PROFANITY": {}},
        "languages": ["en"],
        "doNotStore": true
        }
        """.formatted(text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(jsonInput, headers);

        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return findProfanityScore(response.getBody());
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Show error message to the user to get them to press submit again as error likely caused by simultaneous queries
        }
        return -1;
    }

    public double findProfanityScore(String jsonOutput) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode root = objectMapper.readTree(jsonOutput);
        return root.path("attributeScores")
                .path("PROFANITY")
                .path("summaryScore")
                .path("value")
                .asDouble(-1);
    }
}
