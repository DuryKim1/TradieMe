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
    void testPostFormWithValidValues_NoRooms() throws Exception {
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
    void testPostFormWithValidValues_WithRooms() throws Exception {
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
    void testPostFormWithBlankTitle () throws Exception {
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
                .andExpect(model().attribute("renovationTitleErrorMessage", "Renovation record name cannot be empty"));
    }

    @Test
    void testPostFormWithInvalidTitle () throws Exception {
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
                .andExpect(model().attribute("renovationTitleErrorMessage", "Renovation record name must only include letters, numbers, " +
                        "spaces, dots, commas, hyphens or apostrophes"));
    }

    @Test
    void testPostFormWithEmptyDescription () throws Exception {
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
                .andExpect(model().attribute("renovationDescriptionErrorMessage", "Renovation record description cannot be empty"));
    }

    @Test
    void testPostFormWithTooLongDescription () throws Exception {
        Principal mockPrincipal = Mockito.mock(Principal.class);
        Mockito.when(mockPrincipal.getName()).thenReturn("john@example.com");

        mockMvc.perform(post("/my-renovations/create-renovation")
                        .param("title", "Test")
                        .param("description", "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                "WordsWordsW")
                        .param("rooms", "")
                        .param("prevPage", "")
                        .param("streetAddress", "")
                        .param("suburb","")
                        .param("city", "")
                        .param("postcode", "")
                        .param("country", "").principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(model().attribute("renoName", "Test"))
                .andExpect(model().attribute("renoDescription", "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                        "WordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWordsWords" +
                                "WordsWordsW"))
                .andExpect(model().attribute("renoRooms", "[]"))
                .andExpect(model().attribute("renovationDescriptionErrorMessage", "Renovation record description must be 512 characters or less"));
    }

    @Test
    void testPostWithInvalidRoomName () throws Exception {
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
                .andExpect(model().attribute("renovationRoomErrorMessage","Renovation record room names must only include " +
                        "letters, numbers, spaces, dots, commas, hyphens or apostrophes"));
    }

    @Test
    void testPostWithDuplicateRenovationTitle () throws Exception {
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
                .andExpect(model().attribute("renovationTitleErrorMessage", "Record name is not unique"));
    }

    @Test
    void testPostWithInvalidLocation_EmptyStreetAddress () throws Exception {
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
    void testPostWithInvalidLocation_InvalidStreetAddress () throws Exception {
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
    void testPostWithInvalidLocation_InvalidSuburb () throws Exception {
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
    void testPostWithInvalidLocation_InvalidCity () throws Exception {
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
    void testPostWithInvalidLocation_InvalidPostCode () throws Exception {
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
    void testPostWithInvalidLocation_InvalidCountry () throws Exception {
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
}
