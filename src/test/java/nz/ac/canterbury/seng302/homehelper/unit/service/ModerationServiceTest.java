package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.PerspectiveApiConfig;
import nz.ac.canterbury.seng302.homehelper.service.ModerationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
@ExtendWith(MockitoExtension.class)
public class ModerationServiceTest {

    ModerationService moderationService = new ModerationService(new PerspectiveApiConfig());

    @Test
    public void getRating() throws IOException {
        String result = moderationService.getProfanityScore("Words");
        Assertions.assertEquals(0, result);
    }
}
