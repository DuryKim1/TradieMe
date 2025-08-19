package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RecentRenovationRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    public UserRepository userRepository;
    @Mock
    public RenovationRecordRepository renovationRecordRepository;
    @Mock
    public RecentRenovationRepository recentRenovationRepository;
    @Mock
    public ValidationService validationService;
    @Mock
    public RenovationRecordService renovationRecordService;
    @Mock
    public TaskScheduler taskScheduler;
    @InjectMocks
    public UserService userService;

    @Test
    public void addUser() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        userService.addUser(testUser);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userRepository, times(1)).save(userCaptor.capture());

        User user = userCaptor.getValue();
        Assertions.assertNotNull(user);
        Assertions.assertEquals("John", user.getFirstName());
        Assertions.assertEquals("Doe", user.getLastName());
        Assertions.assertEquals("john@example.com", user.getEmail());
        Assertions.assertEquals("P4$$word", user.getPassword());
    }

    static Stream<Arguments> expectedErrorMessages() {
        return Stream.of(
                Arguments.of(UserService.FIRST_NAME_EMPTY,
                        UserService.FIRST_NAME_EMPTY, "", "", "", ""),
                Arguments.of(UserService.FIRST_NAME_EMPTY +
                                UserService.FIRST_NAME_INVALID_CHARS +
                                UserService.FIRST_NAME_OVER_64_CHARS,
                        UserService.FIRST_NAME_OVER_64_CHARS, "", "", "", ""),
                Arguments.of(UserService.FIRST_NAME_INVALID_CHARS +
                                UserService.LAST_NAME_INVALID_CHARS +
                                UserService.LAST_NAME_OVER_64_CHARS,
                        UserService.FIRST_NAME_INVALID_CHARS, UserService.LAST_NAME_OVER_64_CHARS, "", "", ""),
                Arguments.of(UserService.FIRST_NAME_INVALID_CHARS +
                                UserService.LAST_NAME_INVALID_CHARS +
                                UserService.EMAIL_INVALID,
                        UserService.FIRST_NAME_INVALID_CHARS, UserService.LAST_NAME_INVALID_CHARS, UserService.EMAIL_INVALID, "", ""),
                Arguments.of(UserService.FIRST_NAME_INVALID_CHARS +
                                UserService.LAST_NAME_INVALID_CHARS +
                                UserService.EMAIL_EXISTS,
                        UserService.FIRST_NAME_INVALID_CHARS, UserService.LAST_NAME_INVALID_CHARS, UserService.EMAIL_EXISTS, "", ""),
                Arguments.of(UserService.FIRST_NAME_INVALID_CHARS +
                                UserService.LAST_NAME_INVALID_CHARS +
                                UserService.EMAIL_EXISTS +
                                UserService.PASSWORD_INVALID +
                                UserService.PASSWORDS_DONT_MATCH,
                        UserService.FIRST_NAME_INVALID_CHARS, UserService.LAST_NAME_INVALID_CHARS, UserService.EMAIL_EXISTS,
                        UserService.PASSWORD_INVALID, UserService.PASSWORDS_DONT_MATCH)
        );
    }
    @ParameterizedTest
    @MethodSource("expectedErrorMessages")
    public void getErrorMessages_AllErrorMessagesStringProvided_CorrectSeparateErrorMessagesReturned
            (String allErrorMessages, String firstNameErrorMessage, String lastNameErrorMessage,
             String emailErrorMessage, String passwordErrorMessage, String secondPasswordErrorMessage) {

        List<String> errorMessages = userService.getErrorMessages(allErrorMessages);

        Assertions.assertEquals(firstNameErrorMessage, errorMessages.get(0));
        Assertions.assertEquals(lastNameErrorMessage, errorMessages.get(1));
        Assertions.assertEquals(emailErrorMessage, errorMessages.get(2));
        Assertions.assertEquals(passwordErrorMessage, errorMessages.get(3));
        Assertions.assertEquals(secondPasswordErrorMessage, errorMessages.get(4));
    }

    @Test
    public void generateValidationCode_GenerateTwoCodes_HaveSameLength() {
        when(userRepository.findVerificationCodeByVerificationCode(Mockito.any())).thenReturn(null);
        String code1 = userService.generateValidationCode();
        String code2 = userService.generateValidationCode();
        Assertions.assertEquals(code1.length(), code2.length());
    }

    @Test
    public void generateValidationCode_GenerateTwoCodes_AreUnique() {
        when(userRepository.findVerificationCodeByVerificationCode(Mockito.any())).thenReturn(null);
        String code1 = userService.generateValidationCode();
        String code2 = userService.generateValidationCode();
        Assertions.assertNotEquals(code1, code2);
    }

    @Test
    public void setUserLocation_NonEmptyLocationInfo_LocationInformationSaved() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        List<String> locationInfo = List.of("Street Address", "Suburb", "City", "Postcode", "Country");
        userService.setUserLocation(testUser, locationInfo);
        Assertions.assertEquals("Street Address", testUser.getStreetAddress());
        Assertions.assertEquals("Suburb", testUser.getSuburb());
        Assertions.assertEquals("City", testUser.getCity());
        Assertions.assertEquals("Postcode", testUser.getPostcode());
        Assertions.assertEquals("Country", testUser.getCountry());
    }

    @Test
    public void addJobToUsersMostRecent_NewJobToEmpty_JobIsOnlyRecent() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        testUser.setId(1L);
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        Job job = Mockito.mock(Job.class);
        userService.addJobToUsersMostRecent(testUser.getId(), job);
        Assertions.assertEquals(1, testUser.getRecentJobs().size());
        Assertions.assertEquals(job.getId(), testUser.getRecentJobs().getFirst());
    }

    @Test
    public void addJobToUsersMostRecent_NewJobToFull_JobIsAtFrontAndFull() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        testUser.setId(1L);
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        Job newJob = Mockito.mock(Job.class);
        Job job1 = Mockito.mock(Job.class);
        Job job2 = Mockito.mock(Job.class);
        Job job3 = Mockito.mock(Job.class);
        Job job4 = Mockito.mock(Job.class);
        when(newJob.getId()).thenReturn(5L);
        when(job1.getId()).thenReturn(1L);
        when(job2.getId()).thenReturn(2L);
        when(job3.getId()).thenReturn(3L);
        when(job4.getId()).thenReturn(4L);
        testUser.setRecentJobs(new ArrayList<>(java.util.List.of(job1.getId(), job2.getId(), job3.getId(), job4.getId())));
        userService.addJobToUsersMostRecent(testUser.getId(), newJob);
        Assertions.assertEquals(4, testUser.getRecentJobs().size());
        Assertions.assertEquals(newJob.getId(), testUser.getRecentJobs().getFirst());
        Assertions.assertEquals(job1.getId(), testUser.getRecentJobs().get(1));
        Assertions.assertEquals(job2.getId(), testUser.getRecentJobs().get(2));
        Assertions.assertEquals(job3.getId(), testUser.getRecentJobs().get(3));
        Assertions.assertFalse(testUser.getRecentJobs().contains(job4.getId()));
    }

    @Test
    public void updateUserRecentRenovations_AddToEmptyList_ElementsInOrderNewestFirst() {

        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        RenovationRecord testRenovationRecord1 = new RenovationRecord();
        testRenovationRecord1.setId(1L);
        RenovationRecord testRenovationRecord2 = new RenovationRecord();
        testRenovationRecord2.setId(2L);
        RenovationRecord testRenovationRecord3 = new RenovationRecord();
        testRenovationRecord3.setId(3L);
        RenovationRecord testRenovationRecord4 = new RenovationRecord();
        testRenovationRecord4.setId(4L);
        RenovationRecord testRenovationRecord5 = new RenovationRecord();
        testRenovationRecord5.setId(5L);
        when(renovationRecordService.getRecordById(1L)).thenReturn(testRenovationRecord1);
        when(renovationRecordService.getRecordById(2L)).thenReturn(testRenovationRecord2);
        when(renovationRecordService.getRecordById(3L)).thenReturn(testRenovationRecord3);
        when(renovationRecordService.getRecordById(4L)).thenReturn(testRenovationRecord4);
        when(renovationRecordService.getRecordById(5L)).thenReturn(testRenovationRecord5);

        userService.updateRecentRenovations(testUser, testRenovationRecord1);
        userService.updateRecentRenovations(testUser, testRenovationRecord2);
        userService.updateRecentRenovations(testUser, testRenovationRecord3);
        userService.updateRecentRenovations(testUser, testRenovationRecord4);
        userService.updateRecentRenovations(testUser, testRenovationRecord5);

        List<RenovationRecord> expected = Arrays.asList(testRenovationRecord5, testRenovationRecord4, testRenovationRecord3, testRenovationRecord2, testRenovationRecord1);
        Assertions.assertEquals(expected, userService.getRecentRenovations(testUser));

    }

    @Test
    public void updateUserRecentRenovations_AddRepeatElement_RepeatRemovedAndMadeNewest() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        RenovationRecord testRenovationRecord1 = new RenovationRecord();
        testRenovationRecord1.setId(1L);
        RenovationRecord testRenovationRecord2 = new RenovationRecord();
        testRenovationRecord2.setId(2L);
        RenovationRecord testRenovationRecord3 = new RenovationRecord();
        testRenovationRecord3.setId(3L);
        RenovationRecord testRenovationRecord4 = new RenovationRecord();
        testRenovationRecord4.setId(4L);
        RenovationRecord testRenovationRecord5 = new RenovationRecord();
        testRenovationRecord5.setId(5L);
        when(renovationRecordService.getRecordById(1L)).thenReturn(testRenovationRecord1);
        when(renovationRecordService.getRecordById(2L)).thenReturn(testRenovationRecord2);
        when(renovationRecordService.getRecordById(3L)).thenReturn(testRenovationRecord3);
        when(renovationRecordService.getRecordById(4L)).thenReturn(testRenovationRecord4);
        when(renovationRecordService.getRecordById(5L)).thenReturn(testRenovationRecord5);

        userService.updateRecentRenovations(testUser, testRenovationRecord1);
        userService.updateRecentRenovations(testUser, testRenovationRecord2);
        userService.updateRecentRenovations(testUser, testRenovationRecord3);
        userService.updateRecentRenovations(testUser, testRenovationRecord4);
        userService.updateRecentRenovations(testUser, testRenovationRecord5);
        userService.updateRecentRenovations(testUser, testRenovationRecord3);

        List<RenovationRecord> expected = Arrays.asList(testRenovationRecord3, testRenovationRecord5, testRenovationRecord4, testRenovationRecord2, testRenovationRecord1);
        Assertions.assertEquals(expected, userService.getRecentRenovations(testUser));
    }

    @Test
    public void updateUserRecentRenovations_AddMoreThan10Elements_OldestDeleted() {
        User testUser = new User("John", "Doe", "john@example.com", "P4$$word", null, null);
        RenovationRecord testRenovationRecord1 = new RenovationRecord();
        testRenovationRecord1.setId(1L);
        RenovationRecord testRenovationRecord2 = new RenovationRecord();
        testRenovationRecord2.setId(2L);
        RenovationRecord testRenovationRecord3 = new RenovationRecord();
        testRenovationRecord3.setId(3L);
        RenovationRecord testRenovationRecord4 = new RenovationRecord();
        testRenovationRecord4.setId(4L);
        RenovationRecord testRenovationRecord5 = new RenovationRecord();
        testRenovationRecord5.setId(5L);
        RenovationRecord testRenovationRecord6 = new RenovationRecord();
        testRenovationRecord6.setId(6L);
        RenovationRecord testRenovationRecord7 = new RenovationRecord();
        testRenovationRecord7.setId(7L);
        RenovationRecord testRenovationRecord8 = new RenovationRecord();
        testRenovationRecord8.setId(8L);
        RenovationRecord testRenovationRecord9 = new RenovationRecord();
        testRenovationRecord9.setId(9L);
        RenovationRecord testRenovationRecord10 = new RenovationRecord();
        testRenovationRecord10.setId(10L);
        RenovationRecord testRenovationRecord11 = new RenovationRecord();
        testRenovationRecord11.setId(11L);

        when(renovationRecordService.getRecordById(2L)).thenReturn(testRenovationRecord2);
        when(renovationRecordService.getRecordById(3L)).thenReturn(testRenovationRecord3);
        when(renovationRecordService.getRecordById(4L)).thenReturn(testRenovationRecord4);
        when(renovationRecordService.getRecordById(5L)).thenReturn(testRenovationRecord5);
        when(renovationRecordService.getRecordById(6L)).thenReturn(testRenovationRecord6);
        when(renovationRecordService.getRecordById(7L)).thenReturn(testRenovationRecord7);
        when(renovationRecordService.getRecordById(8L)).thenReturn(testRenovationRecord8);
        when(renovationRecordService.getRecordById(9L)).thenReturn(testRenovationRecord9);
        when(renovationRecordService.getRecordById(10L)).thenReturn(testRenovationRecord10);
        when(renovationRecordService.getRecordById(11L)).thenReturn(testRenovationRecord11);

        userService.updateRecentRenovations(testUser, testRenovationRecord1);
        userService.updateRecentRenovations(testUser, testRenovationRecord2);
        userService.updateRecentRenovations(testUser, testRenovationRecord3);
        userService.updateRecentRenovations(testUser, testRenovationRecord4);
        userService.updateRecentRenovations(testUser, testRenovationRecord5);
        userService.updateRecentRenovations(testUser, testRenovationRecord6);
        userService.updateRecentRenovations(testUser, testRenovationRecord7);
        userService.updateRecentRenovations(testUser, testRenovationRecord8);
        userService.updateRecentRenovations(testUser, testRenovationRecord9);
        userService.updateRecentRenovations(testUser, testRenovationRecord10);
        userService.updateRecentRenovations(testUser, testRenovationRecord11);

        List<RenovationRecord> expected = Arrays.asList(testRenovationRecord11, testRenovationRecord10, testRenovationRecord9, testRenovationRecord8, testRenovationRecord7,
                testRenovationRecord6, testRenovationRecord5, testRenovationRecord4, testRenovationRecord3, testRenovationRecord2);
        Assertions.assertEquals(expected, userService.getRecentRenovations(testUser));
    }
}
