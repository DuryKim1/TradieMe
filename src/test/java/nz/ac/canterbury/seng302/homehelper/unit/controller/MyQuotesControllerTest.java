package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.quote.MyQuotesController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MyQuotesControllerTest {
    @InjectMocks
    private MyQuotesController myQuotesController;
    @Mock
    private QuoteService quoteService;
    @Mock
    private RenovationRecordService renovationRecordService;
    @Mock
    private JobService jobService;
    @Mock
    private UserService userService;
    @Mock
    private Model model;
    @Mock
    private Principal principal;

    @BeforeEach
    public void setUp() {
        User user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user.setId(1L);
        when(userService.getUser(any())).thenReturn(user);
        jobService = Mockito.mock(JobService.class);
        userService = Mockito.mock(UserService.class);
    }

    @Test
    public void getMyQuotesPage_MyQuotesPageTemplateReturned() {
        String viewName = myQuotesController.getMyQuotesPage("no status", 1, 1, model, principal);
        assertEquals("myQuotesTemplate", viewName);
    }
}
