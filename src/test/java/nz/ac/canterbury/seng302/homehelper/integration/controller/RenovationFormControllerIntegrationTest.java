package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.renovations.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
public class RenovationFormControllerIntegrationTest {

    @Autowired
    private RenovationFormController renovationFormController;

    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

    @PostConstruct
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(renovationFormController).build(); }

    @Test
    void testAddRenovationFormWithValidValues_NoRooms() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                .param("title", "Test")
                .param("description", "Valid Description")
                .param("rooms", "")
                .param("prevPage", "")
                .param("streetAddress", "")
                .param("suburb","")
                .param("city", "")
                .param("postcode", "")
                .param("country", "").principal(mockPrincipal));

        ArgumentCaptor<RenovationRecord> argument = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(argument.capture());
        RenovationRecord renovationRecord = argument.getValue();
        Assertions.assertEquals("Test", renovationRecord.getName());
        Assertions.assertEquals("Valid Description", renovationRecord.getDescription());
        Assertions.assertEquals(0, renovationRecord.getRooms().size());
    }

    @Test
    void testAddRenovationFormWithValidValues_WithRooms() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                .param("title", "Test")
                .param("description", "Valid Description")
                .param("rooms", "Kitchen`Bathroom")
                .param("prevPage", "")
                .param("streetAddress", "")
                .param("suburb","")
                .param("city", "")
                .param("postcode", "")
                .param("country", "").principal(mockPrincipal));

        List<String> rooms = new ArrayList<>();
        rooms.add("Kitchen");
        rooms.add("Bathroom");

        ArgumentCaptor<RenovationRecord> argument = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(argument.capture());
        RenovationRecord renovationRecord = argument.getValue();
        Assertions.assertEquals("Test", renovationRecord.getName());
        Assertions.assertEquals("Valid Description", renovationRecord.getDescription());
        Assertions.assertEquals(2, renovationRecord.getRooms().size());
        Assertions.assertEquals(rooms, renovationRecord.getRooms().stream().map(Room::getName).toList());
    }

    @Test
    void testAddRenovationFormWithBlankTitle() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", ""))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationTitleErrorMessage", RenovationRecordService.RENO_TITLE_EMPTY));
    }

    @Test
    void testAddRenovationFormWithInvalidTitle () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "title?")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "title?"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationTitleErrorMessage", RenovationRecordService.RENO_TITLE_INCORRECT_CHARACTER));
    }

    @Test
    void testAddRenovationFormWithEmptyDescription () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", ""))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationDescriptionErrorMessage",
                        RenovationRecordService.RENO_DESCRIPTION_EMPTY));
    }

    @Test
    void testAddRenovationFormWithTooLongDescription () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "A".repeat(513))
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "A".repeat(513)))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationDescriptionErrorMessage",
                        RenovationRecordService.RENO_DESCRIPTION_TOO_LONG));
    }

    @Test
    void testAddRenovationWithInvalidRoomName () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "Kitchen?")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[Kitchen?]"))
                .andExpect(model().attribute("renovationRoomErrorMessage",
                        RenovationRecordService.RENO_ROOM_NAME_INVALID));
    }

    @Test
    void testAddRenovationWithDuplicateRenovationTitle () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        RenovationRecord existingRenovation = new RenovationRecord("Test", "Existing Description",
                new ArrayList<>(), "john@example.com");
        when(renovationRecordRepository.findRenovationRecordsByEmail("john@example.com")).thenReturn(List.of(existingRenovation));

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationTitleErrorMessage",
                        RenovationRecordService.RENO_TITLE_NOT_UNIQUE));
    }

    @Test
    void testAddRenovationWithInvalidLocation_EmptyStreetAddress () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","suburb")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("addressErrorMessage", "Location must contain a street address."))
                .andExpect(model().attributeDoesNotExist("suburbErrorMessage"))
                .andExpect(model().attributeDoesNotExist("cityErrorMessage"))
                .andExpect(model().attributeDoesNotExist("postcodeErrorMessage"))
                .andExpect(model().attributeDoesNotExist("countryErrorMessage"));
    }

    @Test
    void testAddRenovationWithInvalidLocation_InvalidStreetAddress () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "###")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("addressErrorMessage", "Street address contains invalid characters."))
                .andExpect(model().attributeDoesNotExist("suburbErrorMessage"))
                .andExpect(model().attributeDoesNotExist("cityErrorMessage"))
                .andExpect(model().attributeDoesNotExist("postcodeErrorMessage"))
                .andExpect(model().attributeDoesNotExist("countryErrorMessage"));
    }

    @Test
    void testAddRenovationWithInvalidLocation_InvalidSuburb () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "street")
                        .param("suburb","###")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attributeDoesNotExist("addressErrorMessage"))
                .andExpect(model().attribute("suburbErrorMessage", "Suburb contains invalid characters."))
                .andExpect(model().attributeDoesNotExist("cityErrorMessage"))
                .andExpect(model().attributeDoesNotExist("postcodeErrorMessage"))
                .andExpect(model().attributeDoesNotExist("countryErrorMessage"));
    }

    @Test
    void ttestAddRenovationWithInvalidLocation_InvalidCity () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "street")
                        .param("suburb","")
                        .param("city", "###")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attributeDoesNotExist("addressErrorMessage"))
                .andExpect(model().attributeDoesNotExist("suburbErrorMessage"))
                .andExpect(model().attribute("cityErrorMessage", "City contains invalid characters."))
                .andExpect(model().attributeDoesNotExist("postcodeErrorMessage"))
                .andExpect(model().attributeDoesNotExist("countryErrorMessage"));
    }

    @Test
    void testAddRenovationWithInvalidLocation_InvalidPostCode () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "street")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "###")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attributeDoesNotExist("addressErrorMessage"))
                .andExpect(model().attributeDoesNotExist("suburbErrorMessage"))
                .andExpect(model().attributeDoesNotExist("cityErrorMessage"))
                .andExpect(model().attribute("postcodeErrorMessage", "Postcode contains invalid characters."))
                .andExpect(model().attributeDoesNotExist("countryErrorMessage"));
    }

    @Test
    void testAddRenovationWithInvalidLocation_InvalidCountry () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "Valid Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "street")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "###").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "Valid Description"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attributeDoesNotExist("addressErrorMessage"))
                .andExpect(model().attributeDoesNotExist("suburbErrorMessage"))
                .andExpect(model().attributeDoesNotExist("cityErrorMessage"))
                .andExpect(model().attributeDoesNotExist("postcodeErrorMessage"))
                .andExpect(model().attribute("countryErrorMessage", "Country contains invalid characters."));
    }

    @Test
    void testEditRenovationFormWithValidValues_NoRooms() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");
        RenovationRecord record = new RenovationRecord(
                "Record Name", "Record Description", List.of(), "john@example.com");
        record.setId(1L);
        Mockito.when(renovationRecordRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/edit-renovation")
                        .param("title", "New Record Name")
                        .param("oldName", record.getName())
                        .param("description", "New Record Description")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "")
                        .param("id", record.getId().toString())
                        .param("name", record.getName())
                        .param("search", "")
                .principal(mockPrincipal));

        ArgumentCaptor<RenovationRecord> argument = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(argument.capture());
        RenovationRecord renovationRecord = argument.getValue();
        Assertions.assertEquals("New Record Name", renovationRecord.getName());
        Assertions.assertEquals("New Record Description", renovationRecord.getDescription());
        Assertions.assertEquals(0, renovationRecord.getRooms().size());
    }

    @Test
    void testEditRenovationFormWithValidLocationInfo() throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");
        RenovationRecord record = new RenovationRecord(
                "Record Name", "Record Description", List.of(), "john@example.com");
        record.setId(1L);
        renovationRecordService.setRenovationRecordLocation(record, List.of("123 ABC Street", "ABC", "ABC", "123", "ABC"));
        Mockito.when(renovationRecordRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(record));

        mockMvc.perform(post("/my-renovations/edit-renovation")
                .param("title", record.getName())
                .param("oldName", record.getName())
                .param("description", record.getDescription())
                .param("rooms", "")
                .param("prevPage", "")
                .param("streetAddress", "456 XYZ Street")
                .param("suburb","XYZ")
                .param("city", "XYZ")
                .param("postcode", "456")
                .param("country", "XYZ")
                .param("id", record.getId().toString())
                .param("name", record.getName())
                .param("search", "")
                .principal(mockPrincipal));

        ArgumentCaptor<RenovationRecord> argument = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(renovationRecordRepository).save(argument.capture());
        RenovationRecord renovationRecord = argument.getValue();
        Assertions.assertEquals("456 XYZ Street", renovationRecord.getStreetAddress());
        Assertions.assertEquals("XYZ", renovationRecord.getSuburb());
        Assertions.assertEquals("XYZ", renovationRecord.getCity());
        Assertions.assertEquals("456", renovationRecord.getPostcode());
        Assertions.assertEquals("XYZ", renovationRecord.getCountry());
    }
}
