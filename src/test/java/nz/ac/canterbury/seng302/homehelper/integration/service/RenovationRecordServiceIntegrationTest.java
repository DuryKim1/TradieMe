package nz.ac.canterbury.seng302.homehelper.integration.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
public class RenovationRecordServiceIntegrationTest {
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @MockBean
    private RoomRepository roomRepository;
    @Autowired
    private ValidationService validationService;
    @Autowired
    private RenovationRecordService renovationRecordService;

    @Test
    public void editRenovationRecordPublicStatus_StatusGiven_PublicStatusChanged() {
        RenovationRecord renovationRecord = new RenovationRecord("Record Name", "Record Description");
        Assertions.assertFalse(renovationRecord.getIsPublic());
        renovationRecordService.editRenovationRecordPublicStatus(renovationRecord, true);

        ArgumentCaptor<RenovationRecord> recordCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(recordCaptor.capture());
        RenovationRecord capturedRecord = recordCaptor.getValue();
        Assertions.assertTrue(capturedRecord.getIsPublic());
    }
}
