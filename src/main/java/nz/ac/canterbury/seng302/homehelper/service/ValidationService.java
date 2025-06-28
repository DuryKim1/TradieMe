package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ValidationService {


    public ValidationService() {}

    /**
     * Takes a password string and checks that it is not weak i.e checks it is longer than 8 characters,
     * contains a capital letter, contains a lower case letter, and a special character.
     * @param password the password string to be checked.
     * @return true if the password passes all checks, false if the password is weak.
     */
    public boolean checkPassword(String password, User user) {
        boolean containCapital = false;
        boolean containLower = false;
        boolean containNumber = false;
        boolean containSpecial = false;
        char character;

        if (user.getCreatedTimestamp() == null) {
            if (password.contains(LocalDate.now().toString())) {
                return false;
            }
        } else {
            if (password.contains(user.getCreatedTimestamp().toString())) {
                return false;
            }
        }
        if (!user.getEmail().isEmpty() && password.contains(user.getEmail()) ||
                (!user.getFirstName().isEmpty()) && password.contains(user.getFirstName()) ||
                (!user.getLastName().isEmpty() && password.contains(user.getLastName()))) {
            return false;
        }

        if (password.length() < 8) {
            return false;
        }
        for (int i = 0; i < password.length(); i++) {
            character = password.charAt(i);
            if (Character.isDigit(character)) {
                containNumber = true;
            } else if (Character.isUpperCase(character)) {
                containCapital = true;
            } else if (Character.isLowerCase(character)) {
                containLower = true;
            } else if (!Character.isSpaceChar(character)) {
                containSpecial = true;
            }
        }
        return containCapital && containLower && containNumber && containSpecial;
    }

    /**
     * Checks to see if two strings match
     * @param oldPassword the first string to compare.
     * @param newPassword the second string to compare.
     * @return true if the two strings are the same.
     */
    public boolean passwordMatch(String oldPassword, String newPassword) {
        return Objects.equals(oldPassword, newPassword);
    }

    /**
     * Checks if the name is only letters, '-', ''', or ' ' characters.
     * @param name the string to be checked.
     * @return true if the name meets the checks, false if the name contains any other characters.
     */
    public boolean checkName(String name){
        char character;
        for (int i = 0; i < name.length(); i++) {
            character = name.charAt(i);
            if (!Character.isAlphabetic(character) && character != '-' && character != '\'' && !Character.isSpaceChar(character)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if the name of a record includes any characters it's not supposed to have
     * @param name String of the name of a renovation record
     */
    public boolean containsNonAlphaNumeric(String name) {
        Pattern p = Pattern.compile("[^\\p{L}\\p{N} .,'-]"); //ChatGPT used to find how to make regular expression
        return p.matcher(name).find();
    }

    /**
     * Checks that a given name string is 64 characters long or less.
     * @param name the string to be checked.
     * @return true if the name is 64 or less characters long, false if the string is longer than 64 characters.
     */
    public boolean correctNameLength(String name) {
        return name.length() <= 64;
    }

    /**
     * Checks that a given description string is 512 characters long or less
     * @param description the string to be checked
     * @return true if the description is 512 characters long or less, false if the string is longer than 512 characters
     */
    public boolean correctDescriptionLength(String description) {
        return description.length() <= 512;
    }

    /**
     * Checks if a given string is empty.
     * @param string the string to be checked.
     * @return true if the string is empty, false otherwise.
     */
    public boolean stringEmpty(String string) {
        return string == null || string.trim().isEmpty();
    }

    /**
     * Checks to make sure that the email is of the form 'jane@example.com'.
     * @param email the string to check
     * @return true if the email string is of the correct form, false otherwise.
     */
    public boolean checkEmailForm(String email) {
        String emailRegex = "^(?!.*\\.\\.)[\\p{L}\\p{N}\\p{M}་!#$%&'*+/=?^_`{|}~.-]+@[\\p{L}\\p{N}\\p{M}་-]+(?:\\.[\\p{L}\\p{N}\\p{M}་-]+)*\\.[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    /**
     * Checks if a given file is a valid file type for a user image
     * @param file a file submitted by the user
     * @return true if image is valid type and fasle if not
     */
    public boolean checkImageType(MultipartFile file) {
        List<String> validTypes = new ArrayList<>();
        validTypes.add("image/jpeg");
        validTypes.add("image/png");
        validTypes.add("image/svg+xml");
        String fileType = file.getContentType();
        return validTypes.contains(fileType);
    }

    /**
     * Checks if a given file is larger than 10MB
     * @param file a file submitted by the user
     * @return true if the image is smaller than 10MB and false if not
     */
    public boolean checkImageSize(MultipartFile file) {
        return file.getSize() <= 10000000;
    }

    /**
     * Checks if the location information provided has at least a street address
     * @param locationInfo List of location information, containing street address, suburb, city, postcode and country
     * @return True if there is at least a street address and false if not
     */
    public boolean correctLocationInfo(List<String> locationInfo) {
        if (locationInfo.get(0) == null) {
            for (String location : locationInfo.subList(1, locationInfo.size())) {
                if (location != null) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Checks the street address for a location such that it contains only
     * letters, hyphen, apostrophe, number, space, dot
     * @param streetAddress the street address string to be checked.
     * @return true if the string contains only accepted characters, false otherwise.
     */
    public boolean checkStreetAddress(String streetAddress) {
        String addressRegex = "^[\\p{L}\\p{N}\\s.'-]*$";
        Pattern pattern = Pattern.compile(addressRegex);
        Matcher matcher = pattern.matcher(streetAddress);
        return matcher.matches();
    }

    /**
     * Checks the suburb for a location such that it contains only
     * letters, hyphen, apostrophe, number, space
     * @param suburb the suburb string to be checked.
     * @return true if the string contains only accepted characters, false otherwise.
     */
    public boolean checkSuburb(String suburb) {
        String suburbRegex = "^[\\p{L}\\p{N}\\s'-]*$";
        Pattern pattern = Pattern.compile(suburbRegex);
        Matcher matcher = pattern.matcher(suburb);
        return matcher.matches();
    }

    /**
     * Checks the city for a location such that it contains only
     * letter, hyphen, apostrophe, space
     * @param city the city string to be checked.
     * @return true if the string contains only accepted characters, false otherwise.
     */
    public boolean checkCity(String city) {
        String cityRegex = "^[\\p{L}\\s'-]*$";
        Pattern pattern = Pattern.compile(cityRegex);
        Matcher matcher = pattern.matcher(city);
        return matcher.matches();
    }

    /**
     * Checks the post code for a location such that it only contains
     * letters, number, single space
     * @param postCode the post code string to be checked.
     * @return true if the string contains only accepted characters, false otherwise.
     */
    public boolean checkPostCode(String postCode) {
        String postCodeRegex = "^[\\p{L}\\p{N}]* ?[\\p{L}\\p{N}]*$";
        Pattern pattern = Pattern.compile(postCodeRegex);
        Matcher matcher = pattern.matcher(postCode);
        return matcher.matches();
    }

    /**
     * Checks the country of a location such that it only contains
     * letters, hyphen, apostrophe, single space
     * @param country the country string to be checked.
     * @return true if the string contains only accepted characters, false otherwise.
     */
    public boolean checkCountry(String country) {
        String countryRegex = "^[\\p{L}-']* ?[\\p{L}-']*$";
        Pattern pattern = Pattern.compile(countryRegex);
        Matcher matcher = pattern.matcher(country);
        return matcher.matches();
    }

    /**
     * Checks a location to see if the components are considered valid.
     * @param locationInfo the location to check.
     * @return A list of the components that are not considered valid.
     */
    public List<String> checkLocation(List<String> locationInfo) {
        List<String> errorList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            switch (i) {
               case 0:
                   if (locationInfo.get(i) != null && !checkStreetAddress(locationInfo.get(i))) {
                       errorList.add("ADDRESS");
                   }
                   break;
               case 1:
                   if (locationInfo.get(i) != null && !checkSuburb(locationInfo.get(i))) {
                       errorList.add("SUBURB");
                   }
                   break;
               case 2:
                   if (locationInfo.get(i) != null && !checkCity(locationInfo.get(i))) {
                       errorList.add("CITY");
                   }
                   break;
               case 3:
                   if (locationInfo.get(i) != null && !checkPostCode(locationInfo.get(i))) {
                       errorList.add("POSTCODE");
                   }
                   break;
               case 4:
                   if (locationInfo.get(i) != null && !checkCountry(locationInfo.get(i))) {
                       errorList.add("COUNTRY");
                   }
                   break;
            }
        }
        return errorList;
    }

    /**
     * Checks that the tag string contains a letter and that it is of a valid length.
     * @param tag the tag string to be checked.
     * @return a string containing the errors with the checked tag.
     *          'LETTER' is contained in the error string if the tag does not contain any letters.
     *          'LENGTH' is contained if the length of the tag is too long (i.e. greater than 256)
     */
    public String checkTagFormat(String tag) {
        String error = "";

        String tagRegex = "^.*[\\p{L}].*$";
        Pattern pattern = Pattern.compile(tagRegex);
        Matcher matcher = pattern.matcher(tag);
        if (!matcher.matches()) {
            error += "LETTER";
        }
        if (tag.length() > 15) {
            error += "LENGTH";
        }
        if (tag.contains("&") || tag.contains(";")) {
            error += " BAD-CHARACTERS";
        }
        return error;
    }

    public Boolean tagNameContainsLetters(String tagName) {
        String tagRegex = "^.*[\\p{L}].*$";
        Pattern pattern = Pattern.compile(tagRegex);
        Matcher matcher = pattern.matcher(tagName);
        return matcher.matches();
    }

    public Boolean correctTagNameLength(String tagName) {
        return tagName.length() <= 15;
    }

    public Boolean tagNameContainsInvalidCharacters(String tagName) {
        return tagName.contains("&") || tagName.contains(";");
    }

    /**
     * Checks to see if a record has less than 5 tags currently.
     * Used to check if another tag can be added to a renovation record.
     * @param record the renovation record to check tags.
     * @return true if the record has less than 5 tags, false otherwise.
     */
    public Boolean checkTagsLessThanFive(RenovationRecord record) {
        return record.getTags().size() < 5;
    }

    /**
     * Checks if a renovation record already contains a tag
     * @param record the renovation to check
     * @param tagName the tag name to check
     * @return true if the renovation record contains the tag, false otherwise.
     */
    public Boolean checkRenovationContainsTag(RenovationRecord record, String tagName) {
        return record.getTags().stream().map(Tag::getName).toList().contains(tagName);
    }

    /**
     * Checks a tag and gets all the errors associated with that tag.
     * @param record (RenovationRecord) the renovation record the tag is being added to.
     * @param tag (String) the tag being added
     * @return a string containing the errors for the tag.
     *          'LETTER' is contained in the error string if the tag does not contain any letters.
     *          'LENGTH' is contained if the length of the tag is too long (i.e. greater than 256)
     *          'TAG-NUM' is contained if the renovation record already has 5 tags.
     *          'TAG_EXISTS' is contained if the renovation record already has the tag.
     */
    public String tagErrors(RenovationRecord record, String tag) {
        String error = "";
        error += checkTagFormat(tag);

        if (!checkTagsLessThanFive(record)) {
            error += " TAG-NUM";
        }

        if (checkRenovationContainsTag(record, tag)) {
            error += " TAG-EXISTS";
        }
        return error;
    }

}
