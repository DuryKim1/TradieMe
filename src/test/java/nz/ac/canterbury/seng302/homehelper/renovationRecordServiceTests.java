package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class renovationRecordServiceTests {

    @Mock
    private RenovationRecordRepository renovationRecordRepository;

    @Test
    void checkGoodRenovationName() {
        String name = "Kitchen";
        ValidationService validationService = new ValidationService();
        assertFalse(validationService.containsNonAlphaNumeric(name));
    }

}
