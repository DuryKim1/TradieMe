package nz.ac.canterbury.seng302.homehelper;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PerspectiveApiConfig {

    @Value("${perspective.api.key}")
    private String apiKey;

    public String getApiKey() {
        System.out.println("apiKey: " + apiKey);
        return apiKey;
    }
}
