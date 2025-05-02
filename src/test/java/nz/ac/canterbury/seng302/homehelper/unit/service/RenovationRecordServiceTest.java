package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RenovationRecordServiceTest {
    @Mock
    public RenovationRecordRepository renovationRecordRepository;
    @Mock
    public RoomRepository roomRepository;
    @InjectMocks
    public RenovationRecordService renovationRecordService;

    @Test
    public void setRenovatinRecordLocation_NonEmptyLocationInfo_LocationInformationSaved() {
        RenovationRecord testRecord = new RenovationRecord("Name", "Description");
        List<String> locationInfo = List.of("Street Address", "Suburb", "City", "Postcode", "Country");
        renovationRecordService.setRenovationRecordLocation(testRecord, locationInfo);
        Assertions.assertEquals("Street Address", testRecord.getStreetAddress());
        Assertions.assertEquals("Suburb", testRecord.getSuburb());
        Assertions.assertEquals("City", testRecord.getCity());
        Assertions.assertEquals("Postcode", testRecord.getPostcode());
        Assertions.assertEquals("Country", testRecord.getCountry());
    }

    @Test
    public void setUserLocation_EmptyLocationInfo_LocationInformationSetToNull() {
        RenovationRecord testRecord = new RenovationRecord("Name", "Description");
        List<String> locationInfo = List.of("", "", "", "", "");
        renovationRecordService.setRenovationRecordLocation(testRecord, locationInfo);
        Assertions.assertNull(testRecord.getStreetAddress());
        Assertions.assertNull(testRecord.getSuburb());
        Assertions.assertNull(testRecord.getCity());
        Assertions.assertNull(testRecord.getPostcode());
        Assertions.assertNull(testRecord.getCountry());
    }
}
