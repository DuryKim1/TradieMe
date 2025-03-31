package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Custom Authentication Provider class, to allow for handling authentication in any way we see fit.
 * In this case using our existing {@link User}
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {
    /**
     * Autowired user service for custom authentication using our own user objects
     */
    @Autowired
    private UserService userService;
    private ValidationService validationService = new ValidationService();
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    Logger Logger = LoggerFactory.getLogger(CustomAuthenticationProvider.class);

    public CustomAuthenticationProvider() {
        super();
    }

    /**
     * Custom authenticaton implementation
     *
     * @param authentication An implementation object that must have non-empty email (name) and password (credentials)
     * @return A new {@link UsernamePasswordAuthenticationToken} if email and password are valid with users authorities
     */
    @Override
    public Authentication authenticate(Authentication authentication) {
        String email = String.valueOf(authentication.getName());
        String password = String.valueOf(authentication.getCredentials());
        if (email == null || email.isEmpty() || password == null) {
            throw new BadCredentialsException("Email address must be in the form ‘jane@doe.nz‘");
        }
        User u = userService.getUser(email);
        if (!validationService.checkEmailForm(email)) {
           throw new BadCredentialsException("Email address must be in the form ‘jane@doe.nz‘");
        }
        if (u == null) {
            throw new BadCredentialsException("The email address is unknown, or the password is invalid");
        }
        if (!passwordEncoder.matches(password, u.getPassword()) || password.isEmpty()) {
            throw new BadCredentialsException("The email address is unknown, or the password is invalid");
        }
        return new UsernamePasswordAuthenticationToken(u.getEmail(), null, u.getAuthorities());
    }


    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}

