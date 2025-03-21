package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service class for User, defined by the @link{Service} annotation.
 * This class links automatically with @link{UserRepository}, see the @link{Autowired} annotation below
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final ValidationService validationService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, ValidationService validationService) {
        this.userRepository = userRepository;
//        validationService = new ValidationService();
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.validationService = validationService;
    }

    /**
     * Gets all Users from persistence
     * @param email string to search on name (partial matching)
     * @return all UserResults currently saved in persistence
     */
    public User getUser(String email) {
        return userRepository.findByEmailContainingIgnoreCase(email);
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
//        List<String> errors = new ArrayList<>();
//
//        if (user == null) {
//            throw new IllegalArgumentException("User object cannot be null.");
//        }
//        if (!validationService.checkName(user.getFirstName()) || !validationService.checkNameLength(user.getFirstName()) || !validationService.checkName(user.getLastName()) || !validationService.checkNameLength(user.getLastName())) {
//            errors.add("Please provide a valid name.");
//        }
//        if (!validationService.checkEmailForm(user.getEmail())) {
//            errors.add("Please provide a valid email.");
//        }
//        if (!validationService.checkPassword(user.getPassword())) {
//            errors.add("Please provide a valid password.");
//        }
//        if (!userRepository.findUserByEmail(user.getEmail()).isEmpty()) {
//            errors.add("This email is already is use");
//        }
//        if (!errors.isEmpty()) {
//            throw new IllegalArgumentException(String.join(" ", errors));
//        }
        user.setCreatedTimestamp(LocalDateTime.now());
        return userRepository.save(user);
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
        } else if (!checkEmailUnique(user.getEmail())) {
            throw new IllegalArgumentException("This email address is already in use");
        } else if (!validationService.checkPassword(user.getPassword())) {
            throw new IllegalArgumentException("Your password must be at least 8 " +
                    "characters long and include at least one uppercase letter, one lowercase letter, one number" +
                    ", and one special character.");
        } else if (!validationService.passwordMatch(user.getPassword(), secondPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }
    }

//    public String generateValidationCode(User user) {
//        Random r = new Random();
//        String verificationCode = String.format("%04d", Integer.valueOf(r.nextInt(1001)));
//
//        user.setVerificationCode(verificationCode);
//        return verificationCode;
//    }


    /**
     * checks if a user already has the email that is passed in
     * @param email the email that is going to be checked
     * @return true if there is no user that is already associated with that email
     */
    public boolean checkEmailUnique(String email){
        return userRepository.findByEmailContainingIgnoreCase(email) != null;
    }



}
