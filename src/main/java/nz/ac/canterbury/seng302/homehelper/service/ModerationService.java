package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.PerspectiveApiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
        try {
            String url = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=";
            String jsonInput = """
            {
              "comment": {"text": "%s"},
              "requestedAttributes": {"PROFANITY": {}},
              "languages": ["en"],
              "doNotStore": true
            }
            """.formatted(text);
            URI uri = new URI(url + config.getApiKey());
            URL serverUrl = uri.toURL();
            URLConnection urlConnection = serverUrl.openConnection();
            HttpURLConnection conn = (HttpURLConnection) urlConnection;
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("HTTP error code: " + responseCode);
            }

            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line.trim());
                }
            }
            String responseBody = response.toString();
            System.out.println(responseBody);
            String marker = "\"value\": ";
            int start = responseBody.indexOf(marker);
            start += marker.length();
            int end = responseBody.indexOf(",", start);
            String scoreStr = responseBody.substring(start, end);
            return Double.parseDouble(scoreStr);
        } catch (IOException e) {
            return -1;
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }
}
