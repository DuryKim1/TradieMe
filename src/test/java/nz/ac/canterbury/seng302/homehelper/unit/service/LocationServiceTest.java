package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.service.LocationService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public class LocationServiceTest {

    private final ValidationService validationService = new ValidationService();
    private final LocationService locationService = new LocationService(validationService);

    @Test
    public void validLocation_NoErrors() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "PostCode", "Country");
        Assertions.assertEquals("", locationService.locationErrors(locations));
    }

    @Test
    public void InvalidLocationOnlyStreetAddress_InvalidCityPostcodeCountry() {
        List<String> locations = Arrays.asList("Street", null, null, null, null);
        Assertions.assertEquals("CITY_EMPTY POSTCODE_EMPTY COUNTRY_EMPTY", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationNoStreetAddress_InvalidLocation() {
        List<String> locations = Arrays.asList(null, "Suburb", "City", "PostCode", "Country");
        Assertions.assertEquals("INVALID-LOCATION", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationInvalidSuburb_Suburb() {
        List<String> locations = Arrays.asList("Street", "###", "City", "PostCode", "Country");
        Assertions.assertEquals("SUBURB", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationInvalidCity_City() {
        List<String> locations = Arrays.asList("Street", "Suburb", "###", "PostCode", "Country");
        Assertions.assertEquals("CITY", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationInvalidPostCode_PostCode() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "###", "Country");
        Assertions.assertEquals("POSTCODE", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationInvalidStreetAddress_Address() {
        List<String> locations = Arrays.asList("###", "Suburb", "City", "PostCode", "Country");
        Assertions.assertEquals("ADDRESS", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationInvalidCountry_Country() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "PostCode", "###");
        Assertions.assertEquals("COUNTRY", locationService.locationErrors(locations));
    }

    @Test
    public void InvalidLocationNoCityCountry() {
        List<String> locations = Arrays.asList("Street", "Suburb", null, "PostCode", null);
        Assertions.assertEquals("CITY_EMPTY COUNTRY_EMPTY", locationService.locationErrors(locations));
    }

    @Test
    public void InvalidLocationInvalidCityCountry_CityCountry() {
        List<String> locations = Arrays.asList("Street", "Suburb", "###", "PostCode", "###");
        Assertions.assertEquals("CITY COUNTRY", locationService.locationErrors(locations));
    }

    @Test
    public void invalidLocationNoStreetAddressInvalidCity_InvalidLocationCity() {
        List<String> locations = Arrays.asList(null, "Suburb", "###", "PostCode", "Country");
        Assertions.assertEquals("INVALID-LOCATION CITY", locationService.locationErrors(locations));
    }

    @Test
    public void InvalidLocationOnlyStreetAddressInvalidStreetAddress_InvalidAddressCityPostcodeCountry() {
        List<String> locations = Arrays.asList("###", null, null, null, null);
        Assertions.assertEquals("ADDRESS CITY_EMPTY POSTCODE_EMPTY COUNTRY_EMPTY", locationService.locationErrors(locations));
    }


}
