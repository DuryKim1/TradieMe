package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.service.LocationQueryService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class LocationQueryServiceTest {

    private LocationQueryService locationQueryService;

    @BeforeEach
    void setUp() {
        locationQueryService = new LocationQueryService();
    }

    @Test
    public void formatLocationComponents_AllComponentsPresent_BaseString() {
        List<String> locationComponents = List.of("street", "suburb", "city", "postcode", "country");
        Assertions.assertEquals(locationQueryService.formatLocationComponents(locationComponents),
                "street, suburb, city, postcode, country");
    }

}
