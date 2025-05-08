package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@Profile("!test")
public class DataLoader implements CommandLineRunner {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final RenovationRecordService renovationRecordService;
    private final TaskService taskService;
    private final UserRepository userRepository;

    public DataLoader(UserService userService, RenovationRecordService renovationRecordService, TaskService taskService, UserRepository userRepository) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
//        userRepository.deleteAll();
        if (userService.getUser("john@example.com") == null) {
            String hashedPassword = passwordEncoder.encode("P4$$word");
            User newUser = new User("John", "Doe", "john@example.com", hashedPassword, null, null);
            newUser.grantAuthority("ROLE_USER");
            userService.addUser(newUser);
        }
        if (userService.getUser("jane@example.com") == null) {
            String hashedPassword = passwordEncoder.encode("P4$$word");
            User newUser = new User("Jane", "Doe", "jane@example.com", hashedPassword, null, null);
            newUser.grantAuthority("ROLE_USER");
            userService.addUser(newUser);
        }

        if (renovationRecordService.getRenovationRecordsByOwner("john@example.com").isEmpty()) {
            List<Room> rooms = List.of(new Room("Kitchen"), new Room("Bathroom"), new Room("Bedroom"));
            RenovationRecord renovationRecord = new RenovationRecord("Example Renovation Record", "Example Renovation Record", rooms, "john@example.com" );
            RenovationRecord persistedRecord = renovationRecordService.addRenovationRecord(renovationRecord);
            for (int i = 1; i <= 60; i++) {
                Task task = new Task("Example Task "+i, "Example Task "+i, "31/12/2025");
                task.setRenovationRecord(persistedRecord);
                taskService.addTask(task);
            }
            for (int i = 1; i <= 60; i++) {
                List<Room> exampleRooms = List.of(new Room("example room1"), new Room("example room2"), new Room("example room3"));
                RenovationRecord exampleRenovationRecord = new RenovationRecord("Example Renovation Record"+i, "Example Renovation Record"+i, exampleRooms, "john@example.com" );
                renovationRecordService.addRenovationRecord(exampleRenovationRecord);
            }

        }

//        if (renovationRecordService.getRenovationRecordsByOwner("jane@example.com").isEmpty()) {
//            for (int i = 1; i <= 60; i++) {
//                List<Room> exampleRooms = List.of(new Room("example room1"), new Room("example room2"), new Room("example room3"));
//                RenovationRecord renovationRecord = new RenovationRecord("Example Renovation Record"+i, "Example Renovation Record"+i, exampleRooms, "jane@example.com" );
//                renovationRecordService.addRenovationRecord(renovationRecord);
//            }
//        }

//
//        if (renovationRecordService.getRenovationRecordsByOwner("jane@example.com").isEmpty()) {
//            for (int i = 1; i <= 60; i++) {
//                List<Room> exampleRooms = List.of(new Room("example room1"), new Room("example room2"), new Room("example room3"));
//                RenovationRecord renovationRecord = new RenovationRecord("Example Renovation Record"+i, "Example Renovation Record"+i, exampleRooms, "jane@example.com" );
//                renovationRecordService.addRenovationRecord(renovationRecord);
//            }
//        }
    }
}
