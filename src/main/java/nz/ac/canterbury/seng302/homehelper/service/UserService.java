package nz.ac.canterbury.seng302.homehelper.service;


import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service class for User, defined by the @link{Service} annotation.
 * This class links automatically with @link{UserRepository}, see the @link{Autowired} annotation below
 */
@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final ValidationService validationService;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.validationService = new ValidationService();
    }

    /**
     * Gets all Users from persistence
     * @param email string to search on name (partial matching)
     * @return all UserResults currently saved in persistence
     */
    public User getUser(String email) {
        return userRepository.findByEmailContainingIgnoreCase(email);
    }
    public User getUserById(Long id) {
        return userRepository.findUserById(id);
    }
    /**
     * Gets the hashed user password from the database using the user's email.
     * @param email the user email to search with.
     * @return the hashed user password.
     */
    public String getPassword(String email) {
        return userRepository.findPasswordByEmailIgnoreCase(email);
    }

    /**
     * Adds a new user to the database.
     * @param user the new user to be added.
     * @return the user added.
     * @throws IllegalArgumentException when the inputs for the user details do not pass the required checks.
     */
    public User addUser(User user) throws IllegalArgumentException {
        user.setCreatedTimestamp(LocalDateTime.now());
        return userRepository.save(user);
    }

    public void validateUser(User user, String secondPassword) throws IllegalArgumentException {
        if (user == null) {
            throw new IllegalArgumentException("User object cannot be null.");
        } else if (validationService.checkStringEmpty(user.getFirstName())) {
            throw new IllegalArgumentException("First name cannot be empty");
        } else if (!validationService.checkName(user.getFirstName())) {
            throw new IllegalArgumentException("First name must only include letters, spaces, hyphens or apostrophes");
        } else if (!validationService.checkNameLength(user.getFirstName())) {
            throw new IllegalArgumentException("First name must be 64 characters long or less");
        } else if (!validationService.checkName(user.getLastName())) {
            throw new IllegalArgumentException("Last name must only include letters, spaces, hyphens or apostrophes");
        } else if (!validationService.checkNameLength(user.getLastName())) {
            throw new IllegalArgumentException("Last name must be 64 characters long or less");
        } else if (!validationService.checkEmailForm(user.getEmail())) {
            throw new IllegalArgumentException("Email address must be in the form 'jane@doe.nz'");
        } else if (checkEmailUnique(user.getEmail())) {
            throw new IllegalArgumentException("This email address is already in use");
        } else if (!validationService.checkPassword(user.getPassword())) {
            throw new IllegalArgumentException("Your password must be at least 8 " +
                    "characters long and include at least one uppercase letter, one lowercase letter, one number" +
                    ", and one special character.");
        } else if (!validationService.passwordMatch(user.getPassword(), secondPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }
    }

    public void checkUpdate(Long userId, String firstName, String lastName, String email) throws IllegalArgumentException{
        if (!getUserById(userId).getEmail().equals(email)) {
            if (checkEmailUnique(email)) {
                throw new IllegalArgumentException("Email address already in use");}
        } else if (validationService.checkStringEmpty(firstName)) {
            throw new IllegalArgumentException("First name cannot be empty");
        } else if (!validationService.checkName(firstName)){
            throw new IllegalArgumentException("First name must only include letters, spaces, hyphens or apostrophes");
        } else if (!validationService.checkNameLength(firstName)) {
            throw new IllegalArgumentException("First name must be 64 characters long or less");
        } else if (validationService.checkStringEmpty(lastName)) {
            throw new IllegalArgumentException("Last name cannot be empty");
        } else if (!validationService.checkName(lastName)){
            throw new IllegalArgumentException("Last name must only include letters, spaces, hyphens or apostrophes");
        } else if (!validationService.checkNameLength(lastName)) {
            throw new IllegalArgumentException("Last name must be 64 characters long or less");
        } else if (!validationService.checkEmailForm(email)) {
            throw new IllegalArgumentException("Email address must be in the form 'jane@doe.nz'");
        }
    }
    /**
     * checks if a user already has the email that is passed in
     * @param email the email that is going to be checked
     * @return true if there is a user that is already associated with that email
     */
    public boolean checkEmailUnique(String email){
        return userRepository.findByEmailContainingIgnoreCase(email) != null;
    }

    /**
     * uses new details to update existing user details
     * @param userId user's id (doesn't change)
     * @param newEmail user's updated email
     * @param newFirstName user's updated first name
     * @param newLastName user's updated last name
     */
    @Transactional
    public void updateProfile(Long userId, String newEmail, String newFirstName, String newLastName) {
        userRepository.updateDetails(userId, newEmail, newFirstName, newLastName);
    }

}
