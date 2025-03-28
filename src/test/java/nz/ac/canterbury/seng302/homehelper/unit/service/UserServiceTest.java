package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.TaskScheduler;

@Import(UserService.class)
public class UserServiceTest {

    public UserService userService;

    @BeforeEach
    public void setupTests() {
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        Mockito.when(userRepository.findVerificationCodeByVerificationCode(Mockito.any())).thenReturn(null);
        TaskScheduler taskScheduler = Mockito.mock(TaskScheduler.class);
        ValidationService validationService = Mockito.mock(ValidationService.class);
        userService = new UserService(userRepository, validationService, taskScheduler);
    }

    @Test
    public void generateValidationCode_GenerateTwoCodes_HaveSameLength() {
        String code1 = userService.generateValidationCode();
        String code2 = userService.generateValidationCode();
        Assertions.assertEquals(code1.length(), code2.length());
    }

    @Test
    public void generateValidationCode_GenerateTwoCodes_AreUnique() {
        String code1 = userService.generateValidationCode();
        String code2 = userService.generateValidationCode();
        Assertions.assertNotEquals(code1, code2);
    }
}
