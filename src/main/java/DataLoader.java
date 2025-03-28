import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class DataLoader implements CommandLineRunner {
    private UserService userService;
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public DataLoader(UserService userService) {this.userService = userService;}

    @Override
    public void run(String... args) throws Exception {
        if (userService.getUser("john@example.com") == null) {
            String hashedPassword = passwordEncoder.encode("P4$$word");
            String verificationCode = userService.generateValidationCode();
            User newUser = new User("John", "Doe", "john@example.com", hashedPassword, verificationCode);
            newUser.grantAuthority("ROLE_USER");
            userService.addUser(newUser);
        }
        if (userService.getUser("jane@example.com") == null) {
            String hashedPassword = passwordEncoder.encode("P4$$word");
            String verificationCode = userService.generateValidationCode();
            User newUser = new User("Jane", "Doe", "jane@example.com", hashedPassword, verificationCode);
            newUser.grantAuthority("ROLE_USER");
            userService.addUser(newUser);
        }

    }

}
