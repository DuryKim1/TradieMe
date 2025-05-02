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

    public String getProfanityScore(String text) throws IOException {
        try {
            String url = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?&key=";
            final URL serverUrl = new URL(url + config.getApiKey());
            URLConnection urlConnection = serverUrl.openConnection();
            HttpURLConnection httpConnection = (HttpURLConnection) urlConnection;
            httpConnection.setRequestMethod("POST");
            httpConnection.setRequestProperty("Content-Type", "application/json");
            httpConnection.setDoOutput(true);
            BufferedWriter httpRequestBodyWriter = new BufferedWriter(new
                    OutputStreamWriter(httpConnection.getOutputStream()));
            httpRequestBodyWriter.write("{\"comment\": {\"text\": \"" + "Salut mec" + "\"},"
                    + "\"requestedAttributes\": {\"TOXICITY\": {}}}");
            httpRequestBodyWriter.flush();
            httpRequestBodyWriter.close();
            System.out.println("CODE : " + httpConnection.getResponseCode());

            BufferedReader responseBuffer = new BufferedReader(new InputStreamReader((httpConnection.getInputStream())));
            String output;
            while ((output = responseBuffer.readLine()) != null) {
                System.out.println(output);
            }
            httpConnection.disconnect();
            return "a";
        } catch (IOException e) {
            e.printStackTrace();
            return config.getApiKey();
        }
    }
}
