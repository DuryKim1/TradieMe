package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.ExpenseFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.ExpenseService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ActiveProfiles("test")
@SpringBootTest
public class ExpenseFormControllerIntegrationTest {
    @Autowired
    private ExpenseFormController expenseFormController;
    private MockMvc mockMvc;
    @Autowired
    private ExpenseService expenseService;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private ExpenseRepository expenseRepository;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;

    private RenovationRecord record;
    private Job job;
    private Principal principal;

    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(expenseFormController).build();
    }

    @BeforeEach
    public void setup() {
        principal = Mockito.mock(Principal.class);
        Mockito.when(principal.getName()).thenReturn("john@example.com");

        record = new RenovationRecord("Renovation", "Renovation", new ArrayList<>(),
                String.valueOf(principal.getName()));
        record.setId(1L);
        job = new Job("Job", "Job", null);
        job.setId(1L);
        job.setRenovationRecord(record);
        record.setJobs(List.of(job));
        Mockito.when(renovationRecordRepository.findById(record.getId())).thenReturn(Optional.of(record));
        Mockito.when(jobRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(job));
    }

    @Test
    public void getExpenseForm() throws Exception {
        mockMvc.perform(get("/my-renovations/add-expense")
                    .param("name", record.getName())
                    .param("id", Long.toString(record.getId()))
                    .param("jobId", Long.toString(job.getId()))
                    .param("jobName", job.getName()))
                .andExpect(view().name("expenseFormTemplate"))
                .andExpect(model().attribute("renoId", record.getId()))
                .andExpect(model().attribute("renoName", record.getName()))
                .andExpect(model().attribute("jobId", job.getId()))
                .andExpect(model().attribute("jobName", job.getName()));
    }

    static Stream<Arguments> validExpenseInputs() {
        return Stream.of(
                Arguments.of("1", "A"),
                Arguments.of("1", "A".repeat(512)),
                Arguments.of("1.1", "A"),
                Arguments.of(".1", "A")
        );
    }
    @ParameterizedTest
    @MethodSource("validExpenseInputs")
    public void postExpenseForm_ValidInputs_RedirectToDetailsPage(String cost, String description) throws Exception {
        mockMvc.perform(post("/my-renovations/add-expense")
                    .param("name", record.getName())
                    .param("id", Long.toString(record.getId()))
                    .param("jobId", Long.toString(job.getId()))
                    .param("jobName", job.getName())
                    .param("expenseCost", cost)
                    .param("description", description)
                        .principal(principal))
                .andExpect(view().name("redirect:/my-renovations/details?name=" + record.getName() + "&id=" + record.getId()));

        ArgumentCaptor<Expense> expenseCaptor = ArgumentCaptor.forClass(Expense.class);
        Mockito.verify(expenseRepository).save(expenseCaptor.capture());
        Expense capturedExpense = expenseCaptor.getValue();
        Assertions.assertEquals(cost, capturedExpense.getCost());
        Assertions.assertEquals(description, capturedExpense.getDescription());
    }

    static Stream<Arguments> invalidExpenseInputs() {
        return Stream.of(
                Arguments.of("", "A"),
                Arguments.of("1.", "A"),
                Arguments.of("1.1.1", "A"),
                Arguments.of("1", ""),
                Arguments.of("1", "A".repeat(513))
        );
    }
    @ParameterizedTest
    @MethodSource("invalidExpenseInputs")
    public void postExpenseForm_InvalidInputs_ErrorMessageShows(String cost, String description) throws Exception {
        mockMvc.perform(post("/my-renovations/add-expense")
                        .param("name", record.getName())
                        .param("id", Long.toString(record.getId()))
                        .param("jobId", Long.toString(job.getId()))
                        .param("jobName", job.getName())
                        .param("expenseCost", cost)
                        .param("description", description)
                        .principal(principal))
                .andExpect(view().name("expenseFormTemplate"))
                .andExpect(model().attribute("expenseCost", cost))
                .andExpect(model().attribute("description", description));
    }
}
