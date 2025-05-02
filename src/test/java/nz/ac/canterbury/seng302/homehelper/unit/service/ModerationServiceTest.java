package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.PerspectiveApiConfig;
import nz.ac.canterbury.seng302.homehelper.service.ModerationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.io.IOException;


@SpringBootTest
public class ModerationServiceTest {

    @Autowired
    private ModerationService moderationService;

    @Test
    public void getRating() throws IOException {
        double result = moderationService.getProfanityScore("fuck");
        Assertions.assertTrue(result > 0 && result <= 1);
    }
}
