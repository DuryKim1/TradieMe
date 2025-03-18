package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ValidationService {
    private final UserRepository userRepository;

    @Autowired
    public ValidationService(UserRepository userRepository) {this.userRepository = userRepository;}

    public ValidationService() {this.userRepository = null;}

    /**
     * Takes a password string and checks that it is not weak i.e checks it is longer than 8 characters,
     * contains a capital letter, contains a lower case letter, and a special character.
     * @param password the password string to be checked.
     * @return true if the password passes all checks, false if the password is weak.
     */
    public boolean checkPassword(String password) {
        boolean containCapital = false;
        boolean containLower = false;
        boolean containNumber = false;
        boolean containSpecial = false;
        char character;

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
    //TODO: regex??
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
     * Checks that a given name string is 64 characters long or less.
     * @param name the string to be checked.
     * @return true if the name is 64 or less characters long, false if the string is longer than 64 characters.
     */
    public boolean checkNameLength(String name){
        return (name.length() <= 64);
    }

    /**
     * Checks if a given string is empty.
     * @param string the string to be checked.
     * @return true if the string is empty, false otherwise.
     */
    public boolean checkStringEmpty(String string) {
        return(string.isEmpty());
    }

    /**
     * Checks to make sure that the email is of the form 'jane@example.com'.
     * @param email the string to check
     * @return true if the email string is of the correct form, false otherwise.
     */
    public boolean checkEmailForm(String email) {
        String emailRegex = "^[\\p{L}\\p{N}\\p{M}་!#$%^&*()?.-]+@[\\p{L}\\p{N}\\p{M}་.-]+\\.[a-zA-Z]{2,}$";
        Pattern pattern = Pattern.compile(emailRegex);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }


    /**
     * checks if a user already has the email that is passed in
     * @param email the email that is going to be checked
     * @return true if there is no user that is already associated with that email
     */
    public boolean checkEmailUniqueness(String email){
        return userRepository.findByEmailContainingIgnoreCase(email) == null;
        //return userRepository.findUserByEmailNative(email) == null;
    }

}
