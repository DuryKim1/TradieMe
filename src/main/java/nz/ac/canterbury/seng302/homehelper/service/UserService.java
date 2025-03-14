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
    private final UserRepository userRepository;
    private final ValidationService validationService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        validationService = new ValidationService(this.userRepository);
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Gets all Users from persistence
     * @param email string to search on name (partial matching)
     * @return all UserResults currently saved in persistence
     */
    public User getUser(String email) {
//        return userRepository.findByEmail(email)
//                .orElseThrow(() -> new IllegalArgumentException("user with email " + email + " not found"));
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
        List<String> errors = new ArrayList<>();

        if (user == null) {
            throw new IllegalArgumentException("User object cannot be null.");
        }
        if (!validationService.checkName(user.getFirstName()) || !validationService.checkNameLength(user.getFirstName()) || !validationService.checkName(user.getLastName()) || !validationService.checkNameLength(user.getLastName())) {
            errors.add("Please provide a valid name.");
        }
        if (!validationService.checkEmailForm(user.getEmail())) {
            errors.add("Please provide a valid email.");
        }
        if (!validationService.checkPassword(user.getPassword())) {
            errors.add("Please provide a valid password.");
        }
        if (!userRepository.findUserByEmail(user.getEmail()).isEmpty()) {
            errors.add("This email is already is use");
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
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

}
