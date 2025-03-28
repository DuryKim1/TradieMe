package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.User;
import jakarta.transaction.Transactional;

import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service class for User, defined by the @link{Service} annotation.
 * This class links automatically with @link{UserRepository}, see the @link{Autowired} annotation below
 */
@Service
public class UserService {
    private static final long TEN_MINUTES = 600000; // in milliseconds
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final ValidationService validationService;
    private final PasswordEncoder passwordEncoder;
    private final TaskScheduler taskScheduler;

    @Autowired
    public UserService(UserRepository userRepository, ValidationService validationService, TaskScheduler taskScheduler) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.validationService = validationService;
        this.taskScheduler = taskScheduler;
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
    public void addUser(User user) throws IllegalArgumentException {
        user.setCreatedTimestamp(LocalDateTime.now());
        userRepository.save(user);
        taskScheduler.schedule(() -> {
            if (user.getVerificationCode() != null) {
                userRepository.delete(user);
            }
        }, Instant.now().plusMillis(TEN_MINUTES));
    }

    /**
     * Takes a new user password and encodes it and then updates the user details for the user with the given email so that
     * the new hashed password is stored instead of their old one.
     * @param email the email of the user whose password is being updated.
     * @param newPassword the new plaintext password.
     * @throws IllegalArgumentException in the case that there is any problems updating the database.
     */
    public void updateUserPassword(String email, String newPassword) throws IllegalArgumentException {
        userRepository.updatePasswordWithUserEmail(email, passwordEncoder.encode(newPassword));
    }

    /**
     * Validates the given user details to ensure the comply with the validation checks.
     * @param user the user to validate.
     * @param secondPassword the user's password confirmation.
     * @throws IllegalArgumentException throws an error if the user details do not comply with any of the checks.
     */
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
        } else if (!checkEmailIsUnique(user.getEmail())) {
            throw new IllegalArgumentException("This email address is already in use");
        } else if (!validationService.checkPassword(user.getPassword())) {
            throw new IllegalArgumentException("Your password must be at least 8 " +
                    "characters long and include at least one uppercase letter, one lowercase letter, one number" +
                    ", and one special character.");
        } else if (!validationService.passwordMatch(user.getPassword(), secondPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }
    }

    /**
     * Uses {@code getSecureRandomSixDigitCode(r)} to generate a random six-digit code. This function ensures it's not
     * already in the database.
     * @return a string of a six-digit code.
     */
    public String generateValidationCode() {
        SecureRandom random = new SecureRandom();
        String verificationCode = getSecureRandomSixDigitCode(random);
        while (Objects.equals(verificationCode, userRepository.findVerificationCodeByVerificationCode(verificationCode))) {
            verificationCode = getSecureRandomSixDigitCode(random);
        }
        return verificationCode;
    }

    /**
     * Generates a random six-digit code.
     * @param random the random used to generate the code.
     * @return string of a random six-digit code.
     */
    public String getSecureRandomSixDigitCode(SecureRandom random) {
        return String.format("%06d", random.nextInt(999999));
    }

    /**
     * Sets the users verify code to be null, this should happen when the user is being verified.
     * @param user to be verified
     */
    public void updateUserToBeVerified(User user) {
        user.grantAuthority("ROLE_USER");
        user.setUserVerifyCodeNull(); // If an account is verified its code is null
        userRepository.save(user);
    }

    public void checkUpdate(Long userId, String firstName, String lastName, String email) throws IllegalArgumentException{
        if (validationService.checkStringEmpty(firstName)) {
            throw new IllegalArgumentException("First name cannot be empty");
        }
        else if (!validationService.checkName(firstName)){
            throw new IllegalArgumentException("First name must only include letters, spaces, hyphens or apostrophes");
        }
        else if (!validationService.checkNameLength(firstName)) {
            throw new IllegalArgumentException("First name must be 64 characters long or less");
        }
        else if (validationService.checkStringEmpty(lastName)) {
            throw new IllegalArgumentException("Last name cannot be empty");
        }
        else if (!validationService.checkName(lastName)){
            throw new IllegalArgumentException("Last name must only include letters, spaces, hyphens or apostrophes");
        }
        else if (!validationService.checkNameLength(lastName)) {
            throw new IllegalArgumentException("Last name must be 64 characters long or less");
        }
        else if (!validationService.checkEmailForm(email)) {
            throw new IllegalArgumentException("Email address must be in the form 'jane@doe.nz'");
        }
        else if (!checkEmailIsUnique(email)) {
            User checkUser = getUser(email);
            if (!Objects.equals(checkUser.getId(), userId)) {
                throw new IllegalArgumentException("Email address already in use");
            }
        }
    }


    /**
     * checks if a user already has the email that is passed in
     * @param email the email that is going to be checked
     * @return true if there is no user that is already associated with that email
     */
    public boolean checkEmailIsUnique(String email){
        return userRepository.findByEmailContainingIgnoreCase(email) == null;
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
