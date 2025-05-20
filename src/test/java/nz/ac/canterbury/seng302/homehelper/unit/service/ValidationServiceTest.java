package nz.ac.canterbury.seng302.homehelper.unit.service;


import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Arrays;
import java.util.List;

public class ValidationServiceTest {

    private final ValidationService validationService = new ValidationService();
    private final User user = new User("firstName", "lastName", "email@example.com", "P4$$word", null, null);

    @Test
    public void checkPasswordTest() {
        String password = "password";
        boolean result = validationService.checkPassword(password, user);
        Assertions.assertFalse(result);
        String shortPassword = "pass";
        result = validationService.checkPassword(shortPassword, user);
        Assertions.assertFalse(result);
        String capitalizedPassword = "PASSWORD1!";
        result = validationService.checkPassword(capitalizedPassword, user);
        Assertions.assertFalse(result);
        String lowerCasePassword = "password1!";
        Assertions.assertFalse(validationService.checkPassword(lowerCasePassword, user));
        String strongPassword = "Password2!";
        result = validationService.checkPassword(strongPassword, user);
        Assertions.assertTrue(result);
    }

    @Test
    public void passwordMatchTest() {
        String password = "password";
        String password2 = "password2";
        String password3 = "password";
        Assertions.assertFalse(validationService.passwordMatch(password, password2));
        Assertions.assertTrue(validationService.passwordMatch(password, password3));
    }

    @Test
    public void checkNameTest() {
        String name = "name";
        String name2 = "na-me";
        String name3 = "na'me";
        String name4 = "na me";
        String name5 = "na_me";
        Assertions.assertTrue(validationService.checkName(name));
        Assertions.assertTrue(validationService.checkName(name2));
        Assertions.assertTrue(validationService.checkName(name3));
        Assertions.assertTrue(validationService.checkName(name4));
        Assertions.assertFalse(validationService.checkName(name5));
    }

    @Test
    public void checkNameLengthTest() {
        String name = "name";
        String longName = "namenamenamenamenamenamenamenamenamenamenamenamenamenamenamenamenamename";
        Assertions.assertTrue(validationService.correctNameLength(name));
        Assertions.assertFalse(validationService.correctNameLength(longName));
    }

    @Test
    public void checkStringEmptyTest() {
        String name = "name";
        String string = "";
        Assertions.assertFalse(validationService.stringEmpty(name));
        Assertions.assertTrue(validationService.stringEmpty(string));
    }

    @Test
    public void checkEmailTest() {
        String email1 = "email1@example.com";
        String email2 = "email2@exam.ple.com";
        String email3 = "email3@exam-ple.com";
        String email4 = "email4@3xample.com";
        String email5 = "ema!il5@3xample.com";
        String email6 = "email6@exa!mple.com";
        String email7 = "email7@example";
        Assertions.assertTrue(validationService.checkEmailForm(email1));
        Assertions.assertTrue(validationService.checkEmailForm(email2));
        Assertions.assertTrue(validationService.checkEmailForm(email3));
        Assertions.assertTrue(validationService.checkEmailForm(email4));
        Assertions.assertTrue(validationService.checkEmailForm(email5));
        Assertions.assertFalse(validationService.checkEmailForm(email6));
        Assertions.assertFalse(validationService.checkEmailForm(email7));
    }

    @Test
    void checkNonAlphaNumericRenovationName() {
        String name = "Kitchen?";
        Assertions.assertTrue(validationService.containsNonAlphaNumeric(name));
    }

    @Test
    void checkAllowedNonAlphaRenovationName() {
        String name = "Kitchen,.-' ";
        Assertions.assertFalse(validationService.containsNonAlphaNumeric(name));
    }

    @Test
    void validateImage_ValidTypeJpg_ReturnsTrue() {
        MockMultipartFile file = new MockMultipartFile("submittedFile", "test.jpg", "image/jpeg", "test".getBytes());
        Assertions.assertTrue(validationService.checkImageType(file));
    }

    @Test
    void validateImage_ValidTypeSvg_ReturnsTrue() {
        MockMultipartFile file = new MockMultipartFile("submittedFile", "test.svg", "image/svg+xml", "test".getBytes());
        Assertions.assertTrue(validationService.checkImageType(file));
    }

    @Test
    void validateImage_ValidTypePng_ReturnsTrue() {
        MockMultipartFile file = new MockMultipartFile("submittedFile", "test.png", "image/png", "test".getBytes());
        Assertions.assertTrue(validationService.checkImageType(file));
    }

    @Test
    void correctLocationInfo_ValidLocationInfo_ReturnsTrue() {
        List<String> locationInfo = List.of("Street Address", "Suburb", "City", "Postcode", "Country");
        Assertions.assertTrue(validationService.correctLocationInfo(locationInfo));
    }

    @Test
    void correctLocationInfo_OnlyStreetAddress_ReturnsTrue() {
        List<String> locationInfo = Arrays.asList("Street Address", null, null, null, null);
        Assertions.assertTrue(validationService.correctLocationInfo(locationInfo));
    }

    @Test
    void correctLocationInfo_InvalidLocationInfo_ReturnsFalse() {
        List<String> locationInfo = Arrays.asList(null, null, "City", null, "Country");
        Assertions.assertFalse(validationService.correctLocationInfo(locationInfo));
    }

    // Location Checks

    @Test
    void checkStreetAddress_ValidStreetAddressContainsOnlyLetters_ReturnsTrue() {
        String streetAddress = "Street";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsMacron_ReturnsTrue() {
        String streetAddress = "Strāet";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsLettersAndDigits_ReturnsTrue() {
        String streetAddress = "Street Address 123";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsOnlyDigits_ReturnsTrue() {
        String streetAddress = "123";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsLettersAndDigitsAndHyphens_ReturnsTrue() {
        String streetAddress = "Street-Address-123";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsLettersAndApostrophe_ReturnsTrue() {
        String streetAddress = "Str'eet";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_ValidStreetAddressContainsLettersAndDot_ReturnsFalse() {
        String streetAddress = "Str.eet";
        Assertions.assertTrue(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkStreetAddress_InvalidStreetAddress_ReturnsFalse() {
        String streetAddress = "#Street-Address-123#";
        Assertions.assertFalse(validationService.checkStreetAddress(streetAddress));
    }

    @Test
    void checkSuburb_ValidSuburbOnlyLetters_ReturnsTrue() {
        String suburb = "Suburb";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_ValidSuburbContainsMacron_ReturnsTrue() {
        String suburb = "Suburbā";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_ValidSuburbOnlyNumbers_ReturnsTrue() {
        String suburb = "123";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_ValidSuburbOnlyLettersAndNumbers_ReturnsTrue() {
        String suburb = "Suburb 123";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_ValidSuburbLettersAndHyphen_ReturnsTrue() {
        String suburb = "Sub-urb";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_ValidSuburbLettersAndApostrophe_ReturnsTrue() {
        String suburb = "Sub'urb123";
        Assertions.assertTrue(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_InvalidSuburbContainsDot_ReturnsFalse() {
        String suburb = "Sub.urb";
        Assertions.assertFalse(validationService.checkSuburb(suburb));
    }

    @Test
    void checkSuburb_InvalidSuburbContainsInvalidCharacters_ReturnsFalse() {
        String suburb = "$uburb";
        Assertions.assertFalse(validationService.checkSuburb(suburb));
    }

    @Test
    void checkCity_ValidCityOnlyLetters_ReturnsTrue() {
        String city = "City";
        Assertions.assertTrue(validationService.checkCity(city));
    }

    @Test
    void checkCity_ValidCityContainsMacron_ReturnsTrue() {
        String city = "Cityā";
        Assertions.assertTrue(validationService.checkCity(city));
    }

    @Test
    void checkCity_ValidCityLettersAndHyphen_ReturnsTrue() {
        String city = "Ci-ty";
        Assertions.assertTrue(validationService.checkCity(city));
    }

    @Test
    void checkCity_ValidCityLettersAndApostrophe_ReturnsTrue() {
        String city = "Ci'ty";
        Assertions.assertTrue(validationService.checkCity(city));
    }

    @Test
    void checkCity_validCitySpace_ReturnsTrue() {
        String city = "Ci ty";
        Assertions.assertTrue(validationService.checkCity(city));
    }

    @Test
    void checkCity_InvalidCityNumbers_ReturnsFalse() {
        String city = "City123";
        Assertions.assertFalse(validationService.checkCity(city));
    }

    @Test
    void checkCity_InvalidCityDot_ReturnsFalse() {
        String city = "Ci.ty";
        Assertions.assertFalse(validationService.checkCity(city));
    }

    @Test
    void checkCity_InvalidCityInvalidCharacter_ReturnsFalse() {
        String city = "City$";
        Assertions.assertFalse(validationService.checkCity(city));
    }

    @Test
    void checkPostCode_ValidPostCodeOnlyLetters_ReturnsTrue() {
        String postCode = "PostCode";
        Assertions.assertTrue(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_ValidPostCodeContainsMacron_ReturnsTrue() {
        String postCode = "PostCodeā";
        Assertions.assertTrue(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_ValidPostCodeOnlyNumbers_ReturnsTrue() {
        String postCode = "123";
        Assertions.assertTrue(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_ValidPostCodeLettersAndNumbers_ReturnsTrue() {
        String postCode = "PostCode123";
        Assertions.assertTrue(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_ValidPostCodeLettersNumbersAndSingleSpace_ReturnsTrue() {
        String postCode = "PostCode 123";
        Assertions.assertTrue(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_InvalidPostCodeLettersNumbersAndMultipleSpace_ReturnsTrue() {
        String postCode = "Post Code 123";
        Assertions.assertFalse(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_InvalidPostCodeLettersNumbersAndTab_ReturnsTrue() {
        String postCode = "Post    Code123";
        Assertions.assertFalse(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_InvalidPostCodeLettersHyphen_ReturnsFalse() {
        String postCode = "post-code";
        Assertions.assertFalse(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_InvalidPostCodeLettersDot_ReturnsFalse() {
        String postCode = "post.code";
        Assertions.assertFalse(validationService.checkPostCode(postCode));
    }

    @Test
    void checkPostCode_InvalidPostCodeLettersInvalidCharacter_ReturnsFalse() {
        String postCode = "post#code";
        Assertions.assertFalse(validationService.checkPostCode(postCode));
    }

    @Test
    void checkCountry_ValidCountryOnlyLetters_ReturnsTrue() {
        String country = "Country";
        Assertions.assertTrue(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_ValidCountryContainsMacron_ReturnsTrue() {
        String country = "Counātry";
        Assertions.assertTrue(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_ValidCountryLettersAndHyphen_ReturnsTrue() {
        String country = "Coun-try";
        Assertions.assertTrue(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_ValidCountryLettersAndApostrophe_ReturnsTrue() {
        String country = "Coun'try";
        Assertions.assertTrue(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_ValidCountryLettersAndSingleSpace_ReturnsTrue() {
        String country = "Coun try";
        Assertions.assertTrue(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_InvalidCountryLettersAndMultipleSpace_ReturnsFalse() {
        String country = "Coun try f";
        Assertions.assertFalse(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_InvalidCountryLettersAndTab_ReturnsFalse() {
        String country = "Coun     try";
        Assertions.assertFalse(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_InvalidCountryLettersAndDoubleSpace_ReturnsFalse() {
        String country = "Coun  try";
        Assertions.assertFalse(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_InvalidCountryContainsNumber_ReturnsFalse() {
        String country = "Country1";
        Assertions.assertFalse(validationService.checkCountry(country));
    }

    @Test
    void checkCountry_InvalidCountryContainsInvalidCharacter_ReturnsFalse() {
        String country = "Country#";
        Assertions.assertFalse(validationService.checkCountry(country));
    }

    // checkLocation Tests

    @Test
    void checkLocation_ValidLocation_NoErrors() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "PostCode", "Country");
        Assertions.assertTrue(validationService.checkLocation(locations).isEmpty());
    }

    @Test
    void checkLocation_InvalidLocation_Address() {
        List<String> locations = Arrays.asList("###", "Suburb", "City", "PostCode", "Country");
        Assertions.assertEquals(List.of("ADDRESS"), validationService.checkLocation(locations));
    }

    @Test
    void checkLocation_InvalidLocation_Suburb() {
        List<String> locations = Arrays.asList("Street", "###", "City", "PostCode", "Country");
        Assertions.assertEquals(List.of("SUBURB"), validationService.checkLocation(locations));
    }

    @Test
    void checkLocation_InvalidLocation_City() {
        List<String> locations = Arrays.asList("Street", "Suburb", "###", "PostCode", "Country");
        Assertions.assertEquals(List.of("CITY"), validationService.checkLocation(locations));
    }

    @Test
    void checkLocation_InvalidLocation_PostCode() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "###", "Country");
        Assertions.assertEquals(List.of("POSTCODE"), validationService.checkLocation(locations));
    }

    @Test
    void checkLocation_InvalidLocation_Country() {
        List<String> locations = Arrays.asList("Street", "Suburb", "City", "PostCode", "###");
        Assertions.assertEquals(List.of("COUNTRY"), validationService.checkLocation(locations));
    }

    @Test
    void checkLocation_InvalidLocation_StreetAndCountry() {
        List<String> locations = Arrays.asList("###", "Suburb", "City", "PostCode", "###");
        Assertions.assertEquals(List.of("ADDRESS", "COUNTRY"), validationService.checkLocation(locations));
    }

    @Test
    void checkTagFormat_TagContainsOnlyLetters_ReturnsNoErrors() {
        String tag = "Tag";
        Assertions.assertEquals("", validationService.checkTagFormat(tag));
    }

    @Test
    void checkTagFormat_TagContainsLettersAndNumbers_ReturnsNoErrors() {
        String tag = "Tag1";
        Assertions.assertEquals("", validationService.checkTagFormat(tag));
    }

    @Test
    void checkTagFormat_TagContainsLettersAndSymbols_ReturnsNoErrors() {
        String tag = "Tag!";
        Assertions.assertEquals("", validationService.checkTagFormat(tag));
    }

    @Test
    void checkTagFormat_TagContainsOnlyNumbers_ReturnsErrors() {
        String tag = "123";
        Assertions.assertEquals("LETTER", validationService.checkTagFormat(tag).trim());
    }

    @Test
    void checkTagFormat_TagContainsOnlySymbols_ReturnsErrors() {
        String tag = "!$#";
        Assertions.assertEquals("LETTER", validationService.checkTagFormat(tag).trim());
    }

    @Test
    void checkTagFormat_TagContainsNumbersAndSymbols_ReturnsErrors() {
        String tag = "!$#662";
        Assertions.assertEquals("LETTER", validationService.checkTagFormat(tag).trim());
    }

    @Test
    void checkTagFormat_TagLength15_ReturnsNoErrors() {
        String tag = "TagTagTagTagTag";
        Assertions.assertEquals("", validationService.checkTagFormat(tag));
    }

    @Test
    void checkTagFormat_TagLengthGreater15_ReturnsErrors() {
        String tag = "TagTagTagTagTagT";
        Assertions.assertEquals("LENGTH", validationService.checkTagFormat(tag));
    }

    @Test
    void checkTagFormat_TagLengthZero_ReturnsErrors() {
        String tag = "";
        Assertions.assertEquals("LETTER", validationService.checkTagFormat(tag).trim());
    }

    @Test
    void checkRenoTagsAmount_ZeroTags_ReturnsTrue() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertTrue(validationService.checkTagsLessThanFive(record));
    }

    @Test
    void checkRenoTagsAmount_TwoTags_ReturnsTrue() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        Assertions.assertTrue(validationService.checkTagsLessThanFive(record));
    }

    @Test
    void checkRenoTagsAmount_FiveTags_ReturnsFalse() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertFalse(validationService.checkTagsLessThanFive(record));
    }

    @Test
    void checkRenoTagsAmount_MoreThanFiveTags_ReturnsFalse() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        record.addTag(new Tag("f"));
        record.addTag(new Tag("g"));
        Assertions.assertFalse(validationService.checkTagsLessThanFive(record));
    }

    @Test
    void checkRenoContainsTag_ContainTag_ReturnsTrue() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        Assertions.assertTrue(validationService.checkRenovationContainsTag(record, "a"));
    }

    @Test
    void checkRenoContainsTag_DoesNotContainTag_ReturnsFalse() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        Assertions.assertFalse(validationService.checkRenovationContainsTag(record, "b"));
    }

    @Test
    void checkRenoContainsTag_HasNoTags_ReturnsFalse() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertFalse(validationService.checkRenovationContainsTag(record, "b"));
    }

    @Test
    void checkTagErrors_RecordNoTagsTagEmptyString_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertEquals("LETTER", validationService.tagErrors(record, "").trim());
    }

    @Test
    void checkTagErrors_RecordNoTagsTagNameLengthGreaterThan15_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertEquals("LENGTH", validationService.tagErrors(record, "TAGTAGTAGTAGTAGT").trim());
    }

    @Test
    void checkTagErrors_RecordNoTagsTagNameNoLetters_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertEquals("LETTER", validationService.tagErrors(record, "123!@").trim());
    }

    @Test
    void checkTagErrors_RecordNoTagsTagNameValid_ReturnsNoErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        Assertions.assertEquals("", validationService.tagErrors(record, "Tag123").trim());
    }

    @Test
    void checkTagErrors_RecordFiveTagsTagNameValid_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertEquals("TAG-NUM", validationService.tagErrors(record, "Tag123").trim());
    }

    @Test
    void checkTagErrors_RecordFiveTagsTagNameNoLetters_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertEquals("LETTER TAG-NUM", validationService.tagErrors(record, "123!@#").trim());
    }

    @Test
    void checkTagErrors_RecordFiveTagsTagNameEmptyString_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertEquals("LETTER TAG-NUM", validationService.tagErrors(record, "").trim());
    }

    @Test
    void checkTagErrors_RecordFiveTagsTagNameGreaterThan15_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertEquals("LENGTH TAG-NUM", validationService.tagErrors(record, "TAGTAGTAGTAGTAGT").trim());
    }

    @Test
    void checkTagErrors_RecordOneTagTagAlreadyExists_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        Assertions.assertEquals("TAG-EXISTS", validationService.tagErrors(record, "a").trim());
    }

    @Test
    void checkTagErrors_RecordFiveTagsTagAlreadyExists_ReturnsErrors() {
        RenovationRecord record = new RenovationRecord("E", "e", null, "f.o@gmail.com");
        record.addTag(new Tag("a"));
        record.addTag(new Tag("b"));
        record.addTag(new Tag("c"));
        record.addTag(new Tag("d"));
        record.addTag(new Tag("e"));
        Assertions.assertEquals("TAG-NUM TAG-EXISTS", validationService.tagErrors(record, "a").trim());
    }

}
