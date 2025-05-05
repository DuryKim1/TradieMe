package nz.ac.canterbury.seng302.homehelper.unit.service;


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
        MockMultipartFile file = new MockMultipartFile("submittedFile", "test.svg", "image/svg", "test".getBytes());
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
    void correctLocationInfo_InvalidLocationInfo_ReturnsFalse() {
        List<String> locationInfo = Arrays.asList(null, null, "City", null, "Country");
        Assertions.assertFalse(validationService.correctLocationInfo(locationInfo));
    }
}
