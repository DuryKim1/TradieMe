package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final RenovationRecordService renovationRecordService;
    private final TaskService taskService;
    public DataLoader(UserService userService, RenovationRecordService renovationRecordService, TaskService taskService) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
        this.taskService = taskService;
    }

    @Override
    public void run(String... args) {
//        if (userService.getUser("john@example.com") == null) {
//            String hashedPassword = passwordEncoder.encode("P4$$word");
//            User newUser = new User("John", "Doe", "john@example.com", hashedPassword);
//            newUser.grantAuthority("ROLE_USER");
//            userService.addUser(newUser);
//        }
//        if (userService.getUser("jane@example.com") == null) {
//            String hashedPassword = passwordEncoder.encode("P4$$word");
//            User newUser = new User("Jane", "Doe", "jane@example.com", hashedPassword);
//            newUser.grantAuthority("ROLE_USER");
//            userService.addUser(newUser);
//        }
//
//        if (renovationRecordService.getRenovationRecordsByOwner("john@example.com").isEmpty()) {
//            RenovationRecord renovationRecord = new RenovationRecord("test", "example", List.of(), "john@example.com" );
//            renovationRecordService.addRenovationRecord(renovationRecord);
//            RenovationRecord reno = (renovationRecordService.getRenovationRecordsByOwner("john@example.com")).get(0);
//            for (int i = 0; i <= 60; i++) {
//                Task task = new Task("task"+i, "task test", null);
//                task.setRenovationRecord(reno);
//                taskService.addTask(task);
//            }
//        }



    }

}
