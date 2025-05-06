package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
public class RenovationRecordServiceTest {
    @Mock
    public RenovationRecordRepository renovationRecordRepository;
    @Mock
    public RoomRepository roomRepository;
    @InjectMocks
    public RenovationRecordService renovationRecordService;

    @Test
    public void setEmptyLocationsToNull_LocationInfoProvided_EmptyInfoSetToNull() {
        List<String> locationInfo = List.of("", "Suburb", "", "Postcode", "Country");
        locationInfo = renovationRecordService.setEmptyLocationsToNull(locationInfo);
        Assertions.assertNull(locationInfo.get(0));
        Assertions.assertNotNull(locationInfo.get(1));
        Assertions.assertNull(locationInfo.get(2));
        Assertions.assertNotNull(locationInfo.get(3));
        Assertions.assertNotNull(locationInfo.get(4));
    }

    @Test
    public void setRenovationRecordLocation_NonEmptyLocationInfo_LocationInformationSaved() {
        RenovationRecord testRecord = new RenovationRecord("Name", "Description");
        List<String> locationInfo = List.of("Street Address", "Suburb", "City", "Postcode", "Country");
        renovationRecordService.setRenovationRecordLocation(testRecord, locationInfo);
        Assertions.assertEquals("Street Address", testRecord.getStreetAddress());
        Assertions.assertEquals("Suburb", testRecord.getSuburb());
        Assertions.assertEquals("City", testRecord.getCity());
        Assertions.assertEquals("Postcode", testRecord.getPostcode());
        Assertions.assertEquals("Country", testRecord.getCountry());
    }

    static Stream<Arguments> expectedErrorMessages() {
        return Stream.of(
                Arguments.of(RenovationRecordService.RENO_TITLE_NOT_UNIQUE,
                        RenovationRecordService.RENO_TITLE_NOT_UNIQUE, "", ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_NOT_UNIQUE +
                                RenovationRecordService.RENO_TITLE_INCORRECT_CHARACTER,
                        RenovationRecordService.RENO_TITLE_INCORRECT_CHARACTER, "", ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_NOT_UNIQUE +
                                RenovationRecordService.RENO_TITLE_INCORRECT_CHARACTER +
                                RenovationRecordService.RENO_TITLE_EMPTY,
                        RenovationRecordService.RENO_TITLE_EMPTY, "", ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_NOT_UNIQUE +
                                RenovationRecordService.RENO_TITLE_INCORRECT_CHARACTER +
                                RenovationRecordService.RENO_TITLE_EMPTY,
                                RenovationRecordService.RENO_TITLE_TOO_LONG,
                        RenovationRecordService.RENO_TITLE_TOO_LONG, "", ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_TOO_LONG +
                                RenovationRecordService.RENO_DESCRIPTION_EMPTY,
                        RenovationRecordService.RENO_TITLE_TOO_LONG, RenovationRecordService.RENO_DESCRIPTION_EMPTY, ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_TOO_LONG +
                                RenovationRecordService.RENO_DESCRIPTION_EMPTY +
                                RenovationRecordService.RENO_DESCRIPTION_TOO_LONG,
                        RenovationRecordService.RENO_TITLE_TOO_LONG, RenovationRecordService.RENO_DESCRIPTION_TOO_LONG, ""),
                Arguments.of(RenovationRecordService.RENO_TITLE_TOO_LONG +
                                RenovationRecordService.RENO_DESCRIPTION_TOO_LONG +
                                RenovationRecordService.RENO_ROOM_NAME_INVALID,
                        RenovationRecordService.RENO_TITLE_TOO_LONG, RenovationRecordService.RENO_DESCRIPTION_TOO_LONG,
                        RenovationRecordService.RENO_ROOM_NAME_INVALID)
        );
    }
    @ParameterizedTest
    @MethodSource("expectedErrorMessages")
    public void getErrorMessages_AllErrorMessagesStringProvided_CorrectSeparateErrorMessagesReturned
            (String allErrorMessages, String renovationTitleErrorMessage, String renovationDescriptionErrorMessage,
             String renovationRoomsErrorMessage) {

        List<String> errorMessages = renovationRecordService.getErrorMessages(allErrorMessages);

        Assertions.assertEquals(renovationTitleErrorMessage, errorMessages.get(0));
        Assertions.assertEquals(renovationDescriptionErrorMessage, errorMessages.get(1));
        Assertions.assertEquals(renovationRoomsErrorMessage, errorMessages.get(2));
    }
}
