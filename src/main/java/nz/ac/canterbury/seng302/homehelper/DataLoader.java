package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile({"!test"})
public class DataLoader implements CommandLineRunner {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final RenovationRecordService renovationRecordService;
    private final JobService jobService;
    private final TagService tagService;
    private final ExpenseService expenseService;

    public DataLoader(UserService userService, RenovationRecordService renovationRecordService, JobService jobService,
                      TagService tagService, ExpenseService expenseService) {
        this.userService = userService;
        this.renovationRecordService = renovationRecordService;
        this.jobService = jobService;
        this.tagService = tagService;
        this.expenseService = expenseService;
    }

    @Override
    public void run(String... args) {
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
            renovationRecord.setStreetAddress("90 Ilam Road");
            renovationRecord.setSuburb("Ilam");
            renovationRecord.setCity("Christchurch");
            renovationRecord.setPostcode("8041");
            renovationRecord.setCountry("New Zealand");
            RenovationRecord persistedRecord = renovationRecordService.addRenovationRecord(renovationRecord);

            List<Room> jERooms = List.of(new Room("031"), new Room("101"), new Room("110"), new Room("201"));
            RenovationRecord jERenovationRecord = new RenovationRecord("Jack Erskine", "Renovations for bathroom plumbing adding new hand towels. Upgrading heat in some tutorial rooms. Renovations for bathroom plumbing adding new hand towels. Upgrading heat in some tutorial rooms. Renovations for bathroom plumbing adding new hand towels. Upgrading heat in some tutorial rooms.", jERooms, "john@example.com" );
            List<Room> erRooms = List.of(new Room("031"), new Room("101"), new Room("110"), new Room("201"));
            RenovationRecord erRenovationRecord = new RenovationRecord("Ernest Rutherford", "we needed another building", erRooms, "john@example.com" );
            Tag plumbingTag = new Tag("plumbing");
            Tag heatingTag = new Tag("heating");
            Tag computerTag = new Tag("computer");
            Tag flooringTag = new Tag("flooring");
            Tag roofingTag = new Tag("roofing");
            Tag electricityTag = new Tag("electricity");
            erRenovationRecord.setIsPublic(true);
            jERenovationRecord.setIsPublic(true);
            jERenovationRecord.addTag(plumbingTag);
            jERenovationRecord.addTag(heatingTag);
            jERenovationRecord.addTag(computerTag);
            jERenovationRecord.addTag(flooringTag);
            jERenovationRecord.addTag(roofingTag);
            erRenovationRecord.addTag(electricityTag);
            plumbingTag.addRenovationRecord(jERenovationRecord);
            heatingTag.addRenovationRecord(jERenovationRecord);
            computerTag.addRenovationRecord(jERenovationRecord);
            flooringTag.addRenovationRecord(jERenovationRecord);
            roofingTag.addRenovationRecord(jERenovationRecord);
            electricityTag.addRenovationRecord(erRenovationRecord);
            tagService.addTag(plumbingTag);
            tagService.addTag(heatingTag);
            tagService.addTag(computerTag);
            tagService.addTag(flooringTag);
            tagService.addTag(roofingTag);
            tagService.addTag(electricityTag);
            renovationRecordService.addRenovationRecord(erRenovationRecord);
            renovationRecordService.addRenovationRecord(jERenovationRecord);

            for (int i = 1; i <= 65; i++) {
                Job job = new Job("Example Job "+i, "Example Job "+i,
                        "31/12/2025", "13/10/2025");
                job.setRenovationRecord(persistedRecord);
                job.setIsPosted(true);
                jobService.addJob(job);
            }

            Job job = new Job("Start Date Job", "Start Date Job",
                    null, "10/10/2025");
            job.setRenovationRecord(erRenovationRecord);
            job.setIsPosted(true);
            jobService.addJob(job);
            job = new Job("Due Date Job", "Due Date Job",
                    "11/10/2025", null);
            job.setRenovationRecord(erRenovationRecord);
            job.setIsPosted(true);
            jobService.addJob(job);

            for (int i = 1; i <= 100; i++) {
                List<Room> exampleRooms = List.of(new Room("Example Room 1"), new Room("Example Room 2"), new Room("Example Room 3"));
                RenovationRecord exampleRenovationRecord = new RenovationRecord("Example Renovation Record "+i, "Example Renovation Record "+i, exampleRooms, "john@example.com" );
                exampleRenovationRecord.setIsPublic(true);
                renovationRecordService.addRenovationRecord(exampleRenovationRecord);
            }

            job = jobService.getJobById(1);
            for (int i = 1; i <= 100; i++) {
                Expense expense = new Expense("25", "Example expense description " + (i), "Material", "19/07/2025");
                expense.setJob(job);
                expenseService.addExpense(expense);
            }
        }
    }
}
