package nz.ac.canterbury.seng302.homehelper;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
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

            // Different Locations
            RenovationRecord aucklandRenovation = new RenovationRecord("Auckland Epsom Renovation", "Seoul Chicken Epsom", Collections.emptyList(), "john@example.com" );
            aucklandRenovation.setStreetAddress("563 Manukau Road");
            aucklandRenovation.setSuburb("Epsom");
            aucklandRenovation.setCity("Auckland");
            aucklandRenovation.setPostcode("1023");
            aucklandRenovation.setCountry("New Zealand");
            Job jobAuckland = new Job("Epsom Job", "Epsom Example",
                    "31/12/2025", "13/10/2025");
            jobAuckland.setType("Carpentry");
            jobAuckland.setRenovationRecord(aucklandRenovation);
            jobAuckland.setIsPosted(true);
            renovationRecordService.addRenovationRecord(aucklandRenovation);
            jobService.addJob(jobAuckland);

            RenovationRecord aucklandCentralRenovation = new RenovationRecord("Auckland Central Renovation", "Tsujiri Auckland Central", Collections.emptyList(), "john@example.com" );
            aucklandCentralRenovation.setStreetAddress("10 Lorne Street");
            aucklandCentralRenovation.setSuburb("Auckland Central");
            aucklandCentralRenovation.setCity("Auckland");
            aucklandCentralRenovation.setPostcode("1010");
            aucklandCentralRenovation.setCountry("New Zealand");
            RenovationRecord centralPersisted = renovationRecordService.addRenovationRecord(aucklandCentralRenovation);
            Job jobAucklandCentral = new Job("Auckland Job", "Example Job Central",
                    "31/12/2025", "13/10/2025");
            jobAucklandCentral.setType("Carpentry");
            jobAucklandCentral.setRenovationRecord(centralPersisted);
            jobAucklandCentral.setIsPosted(true);
            jobService.addJob(jobAucklandCentral);

            RenovationRecord cambridgeRenovation = new RenovationRecord("Cambridge Renovation", "Mitre 10 MEGA Cambridge", Collections.emptyList(), "john@example.com" );
            cambridgeRenovation.setStreetAddress("1 Oliver Street");
            cambridgeRenovation.setSuburb("");
            cambridgeRenovation.setCity("Cambridge");
            cambridgeRenovation.setPostcode("3434");
            cambridgeRenovation.setCountry("New Zealand");
            RenovationRecord cambridgePersisted = renovationRecordService.addRenovationRecord(cambridgeRenovation);
            Job jobCambridge = new Job("Cambridge Job", "Cambridge Example",
                    "31/12/2025", "13/10/2025");
            jobCambridge.setType("Carpentry");
            jobCambridge.setRenovationRecord(cambridgePersisted);
            jobCambridge.setIsPosted(true);
            jobService.addJob(jobCambridge);

            // Jobs
            Job jobC = new Job("Example Job Carpentry", "Example Job Carpentry",
                    "31/12/2025", "13/10/2025");
            jobC.setType("Carpentry");
            jobC.setRenovationRecord(persistedRecord);
            jobC.setIsPosted(true);
            jobService.addJob(jobC);
            Job jobPl = new Job("Example Job Plumbing", "Example Job Plumbing",
                    "31/12/2025", "13/10/2025");
            jobPl.setType("Plumbing");
            jobPl.setRenovationRecord(persistedRecord);
            jobPl.setIsPosted(true);
            jobService.addJob(jobPl);
            Job jobPla = new Job("Example Job Plastering", "Example Job Plastering",
                    "31/12/2025", "13/10/2025");
            jobPla.setType("Plastering");
            jobPla.setRenovationRecord(persistedRecord);
            jobPla.setIsPosted(true);
            jobService.addJob(jobPla);
            Job jobP = new Job("Example Job Painting", "Example Job Painting",
                    "31/12/2025", "13/10/2025");
            jobP.setType("Painting");
            jobP.setRenovationRecord(persistedRecord);
            jobP.setIsPosted(true);
            jobService.addJob(jobP);
            Job jobI = new Job("Example Job Insulating", "Example Job Insulating",
                    "31/12/2025", "13/10/2025");
            jobI.setType("Insulating");
            jobI.setRenovationRecord(persistedRecord);
            jobI.setIsPosted(true);
            jobService.addJob(jobI);


            for (int i = 1; i <= 95; i++) {
                Job job = new Job("Example Job "+i, "Example Job "+i,
                        "31/12/2025", "13/10/2025");
                job.setType("Electrical");
                job.setRenovationRecord(persistedRecord);
                job.setIsPosted(true);
                jobService.addJob(job);
            }
            for (int i = 1; i <= 100; i++) {
                List<Room> exampleRooms = List.of(new Room("Example Room 1"), new Room("Example Room 2"), new Room("Example Room 3"));
                RenovationRecord exampleRenovationRecord = new RenovationRecord("Example Renovation Record "+i, "Example Renovation Record "+i, exampleRooms, "john@example.com" );
                exampleRenovationRecord.setIsPublic(true);
                renovationRecordService.addRenovationRecord(exampleRenovationRecord);
            }

            Job job = jobService.getJobById(1);
            for (int i = 1; i <= 100; i++) {
                Expense expense = new Expense("25", "Example expense description " + (i), "Material", "19/07/2025");
                expense.setJob(job);
                expenseService.addExpense(expense);
            }


        }
    }
}
