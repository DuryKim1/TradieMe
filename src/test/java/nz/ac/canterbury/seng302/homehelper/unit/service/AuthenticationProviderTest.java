package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.controller.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

@Import(CustomAuthenticationProvider.class)
public class AuthenticationProviderTest {
    private final UserService userService = Mockito.mock(UserService.class);

}
