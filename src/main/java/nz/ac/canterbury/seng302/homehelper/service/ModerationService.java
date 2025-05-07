package nz.ac.canterbury.seng302.homehelper.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.PerspectiveApiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

@Service
public class ModerationService {

    private final PerspectiveApiConfig config;

    @Autowired
    public ModerationService(PerspectiveApiConfig config) {
        this.config = config;
    }


    public double getProfanityScore(String text) throws IOException {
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
