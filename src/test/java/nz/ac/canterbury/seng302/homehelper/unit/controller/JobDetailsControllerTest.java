package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.renovations.JobDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.ExpenseService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JobDetailsControllerTest {
    @Mock
    private JobService jobService;
    @Mock
    private RenovationRecordService renovationRecordService;
    @Mock
    private UserService userService;
    @InjectMocks
    private JobDetailsController jobDetailsController;
    @Mock
    ExpenseService expenseService;

    private Model model;
    private Principal principal;

    @BeforeEach
    public void setup() {
        model = mock(Model.class);
        principal = mock(Principal.class);
        when(principal.getName()).thenReturn("jane@doe.nz");
    }

    @Test
    public void getJobDetailsPage_JobExists_JobDetailsTemplateReturned() {
        User user = new User("J", "D", "jane@doe.nz", "P4$$word", null, null);
        when(userService.getUser("jane@doe.nz")).thenReturn(user);
        Job job = new Job("Job", "Job", null, null);
        job.setId(1L);
        when(jobService.getJobById(1L)).thenReturn(job);
        when(expenseService.getExpensePages(1, job)).thenReturn(new SliceImpl<>(Collections.emptyList()));
        when(expenseService.getPageList(1, job.getExpenses())).thenReturn(new ArrayList<Integer>());

        String viewName = jobDetailsController.getJobDetailsPage(job.getId(), 1, model, principal);

        assertEquals("jobDetailsTemplate", viewName);
    }

    @Test
    public void getJobDetailsPage_JobDoesNotExist_ErrorTemplateReturned() {
        String viewName = jobDetailsController.getJobDetailsPage(1000L, 1, model, principal);
        assertEquals("error", viewName);
    }
}
