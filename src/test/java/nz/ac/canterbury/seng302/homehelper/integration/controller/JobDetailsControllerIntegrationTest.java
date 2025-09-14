package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nz.ac.canterbury.seng302.homehelper.controller.job.JobDetailsController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.*;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class JobDetailsControllerIntegrationTest {
    private static final Logger log = LoggerFactory.getLogger(JobDetailsControllerIntegrationTest.class);
    @Autowired
    private JobDetailsController jobDetailsController;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExpenseService expenseService;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private Principal principal;
    @MockBean
    private QuoteService quoteService;
    @MockBean
    private QuoteRepository quoteRepository;
    @MockBean
    private ExpenseRepository expenseRepository;

    private MockMvc mockMvc;
    private RenovationRecord renovationRecord;
    private User user;
    private Job job;
    private Quote johnQuote;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(jobDetailsController).build();
        user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        when(principal.getName()).thenReturn("jane@doe.nz");

        when(userService.getUser(any())).thenReturn(mock(User.class));
        when(userRepository.findById(any())).thenReturn(Optional.ofNullable(mock(User.class)));

        renovationRecord = new RenovationRecord("Record", "Record", new ArrayList<>(), user.getEmail());
        job = new Job("Job", "Job", null, null);
        job.setId(1L);
        job.setRenovationRecord(renovationRecord);
        job.setIsPosted(true);
        renovationRecord.setJobs(List.of(job));

        for (int i = 1; i <= 150; i++) {
            Expense expense = new Expense("25", "Example expense description " + (i), "Material", "19/07/2025");
            job.addExpense(expense);
        }

        User janeUser = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        johnQuote = new Quote("50", "12" , user.getEmail(), "123456", "Quote");
        johnQuote.setJob(job);
        johnQuote.setUser(janeUser);
        johnQuote.setStatus("Pending");


        when(renovationRecordRepository.findRenovationRecordsByEmail(anyString())).thenReturn(List.of(renovationRecord));
        when(jobRepository.findById(job.getId())).thenReturn(Optional.of(job));
        when(quoteService.checkIfAlreadyQuoted(any(), any())).thenReturn(false);
    }

    @Test
    public void getJobDetailsPage_JobExists_JobDetailsPageReturned() throws Exception {
        user.setId(123L);
        when(jobRepository.findById(Mockito.anyLong())).thenReturn(Optional.ofNullable(job));
        when(userRepository.findByEmailContainingIgnoreCase(anyString())).thenReturn(user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));


        mockMvc.perform(get("/my-renovations/job-details")
                        .param("jobId", job.getId().toString())
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("jobDetailsTemplate"))
                .andExpect(model().attribute("job", job))
                .andExpect(model().attribute("renovationRecord", renovationRecord))
                .andExpect(model().attribute("icons", JobService.ICON_LIST))
                .andExpect(model().attribute("renovationRecords", List.of(renovationRecord)))
                .andExpect(model().attribute("loggedIn", true));
    }

    @Test
    public void getJobDetailsPage_JobDoesNotExist_ErrorPageReturned() throws Exception {
        when(jobRepository.findById(Mockito.anyLong())).thenReturn(null);

        mockMvc.perform(get("/my-renovations/job-details")
                        .param("jobId", "1")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("renovationRecords", List.of(renovationRecord)))
                .andExpect(model().attribute("loggedIn", true));
    }

    @Test
    public void getJobDetailsPage_PageDoesNotExist_ErrorPageReturned() throws Exception {
        when(jobRepository.findById(Mockito.anyLong())).thenReturn(null);

        mockMvc.perform(get("/my-renovations/job-details")
                        .param("jobId", "1")
                        .param("expensesPage", "25")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("renovationRecords", List.of(renovationRecord)))
                .andExpect(model().attribute("loggedIn", true));
    }

    @Test
    public void userInputtedPageForExpensesTab_ValidInput_RedirectsToPaginatedExpensesPage() throws Exception {
        mockMvc.perform(post("/my-renovations/job-details")
                        .param("jobId", "1")
                        .param("expensesPage", "1")
                        .param("quotesPage", "1")
                        .param("expensesPageNumber", "3")
                        .param("fromSearch", String.valueOf(false))
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/my-renovations/job-details?jobId=1&fromSearch=false&expensesPage=3&quotesPage=1"));
    }

    @Test
    public void userInputtedPageForQuotesTab_ValidInput_RedirectsToPaginatedQuotesPage() throws Exception {
        mockMvc.perform(post("/my-renovations/job-details")
                        .param("jobId", "1")
                        .param("expensesPage", "1")
                        .param("quotesPage", "1")
                        .param("quotesPageNumber", "3")
                        .param("fromSearch", String.valueOf(false))
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/my-renovations/job-details?jobId=1&fromSearch=false&expensesPage=1&quotesPage=3"));
    }

    static Stream<Arguments> jobStatuses() {
        return Stream.of(
                Arguments.of("Not Started"),
                Arguments.of("In Progress"),
                Arguments.of("Completed"),
                Arguments.of("Cancelled"),
                Arguments.of("Blocked")
        );
    }
    @ParameterizedTest
    @MethodSource("jobStatuses")
    public void updateJobStatus_NewStatusSet_JobStatusChangedToNewStatus(String jobStatus) throws Exception {
        Mockito.when(jobRepository.findById(Mockito.anyLong())).thenReturn(Optional.of(job));

        mockMvc.perform(post("/my-renovations/update-job-status")
                        .param("jobId", "1")
                        .param("newJobStatus", jobStatus).principal(principal))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        Mockito.verify(jobRepository).save(jobCaptor.capture());
        job = jobCaptor.getValue();
        Assertions.assertEquals(jobStatus, job.getStatus());
    }

    @Test
    public void acceptQuote_WithRetract_RedirectedToMyQuotesPage() throws Exception {
        when(quoteService.findQuoteById(1L)).thenReturn((johnQuote));

        mockMvc.perform(post("/my-renovations/job-details/accept-quote")
                        .param("quoteId", "1")
                        .param("retract", "true")
                        .param("jobId", "1")
                        .param("quotesPage", "1")
                        .param("expensesPage", "1")
                        .param("fromSearch", "false")
                        .principal(principal))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
        Mockito.verify(quoteService).addQuote(quoteCaptor.capture());
        Quote capturedQuote = quoteCaptor.getValue();
        Assertions.assertEquals("Accepted", capturedQuote.getStatus());
        Assertions.assertFalse(capturedQuote.getJob().getIsPosted());
    }

    @Test
    public void acceptQuote_WithoutRetract_RedirectedToMyQuotesPage() throws Exception {
        when(quoteService.findQuoteById(1L)).thenReturn((johnQuote));

        mockMvc.perform(post("/my-renovations/job-details/accept-quote")
                        .param("quoteId", "1")
                        .param("retract", "false")
                        .param("jobId", "1")
                        .param("quotesPage", "1")
                        .param("expensesPage", "1")
                        .param("fromSearch", "false")
                        .principal(principal))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
        Mockito.verify(quoteService).addQuote(quoteCaptor.capture());
        Quote capturedQuote = quoteCaptor.getValue();
        Assertions.assertEquals("Accepted", capturedQuote.getStatus());
        Assertions.assertTrue(capturedQuote.getJob().getIsPosted());
    }

    @Test
    public void rejectQuotesTest() throws Exception {

        User johnUser = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        Quote johnQuote = new Quote("50", "12" , user.getEmail(), "123456", "Quote");
        johnQuote.setJob(job);
        johnQuote.setUser(johnUser);
        johnQuote.setStatus("Pending");


        when(quoteService.findQuoteById(1L)).thenReturn((johnQuote));

        MvcResult mvcResult = mockMvc.perform(post("/my-renovations/job-details/reject-quote")
                        .param("quoteId", "1")
                        .param("jobId", "1")
                        .param("quotesPage", "1")
                        .param("expensesPage", "1")
                        .param("fromSearch", "false")
                        .principal(principal))
                .andExpect(view().name("redirect:/my-renovations/job-details?jobId=1&fromSearch=false&expensesPage=1&quotesPage=1#nav-quotes"))
                .andReturn();

        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
        Mockito.verify(quoteService).addQuote(quoteCaptor.capture());

        Quote quote = quoteCaptor.getValue();
        Assertions.assertEquals("rejected", quote.getStatus().toLowerCase());
    }

    @Test
    public void acceptQuote_WithoutRetractWithExpenseTransfer_RedirectedToMyQuotesPageExpenseCreated() throws Exception {
        when(quoteService.findQuoteById(1L)).thenReturn((johnQuote));

        mockMvc.perform(post("/my-renovations/job-details/accept-quote")
                        .param("quoteId", "1")
                        .param("retract", "false")
                        .param("transfer", "true")
                        .param("jobId", "1")
                        .param("quotesPage", "1")
                        .param("expensesPage", "1")
                        .param("fromSearch", "false")
                        .principal(principal))
                .andExpect(status().is3xxRedirection());

        ArgumentCaptor<Expense> expenseArgumentCaptor = ArgumentCaptor.forClass(Expense.class);
        Mockito.verify(expenseRepository, Mockito.times(1)).save(expenseArgumentCaptor.capture());
        Expense expense = expenseArgumentCaptor.getValue();
        Assertions.assertEquals(johnQuote.getPrice(), expense.getCost());
        Assertions.assertEquals("Quote", expense.getCategory());
        Assertions.assertEquals("Quote from Jane Doe", expense.getDescription());
    }

//    @Test
//    public void rateTradie() throws Exception {
//
//        List<TradieRating> mockedRatings = new ArrayList<>();
//        TradieRating tradieRating1 = new TradieRating();
//        tradieRating1.setRating(0);
//        tradieRating1.setTradieId(1L);
//        mockedRatings.add(tradieRating1);
//        TradieRating tradieRating2 = new TradieRating();
//        tradieRating2.setRating(4);
//        tradieRating2.setTradieId(1L);
//        mockedRatings.add(tradieRating2);
//        TradieRating tradieRating3 = new TradieRating();
//        tradieRating3.setRating(-1);
//        tradieRating3.setTradieId(1L);
//        mockedRatings.add(tradieRating3);
//        TradieRating tradieRating4 = new TradieRating();
//        tradieRating4.setRating(6);
//        tradieRating4.setTradieId(1L);
//        mockedRatings.add(tradieRating4);
//
//        ObjectMapper mapper = mock(ObjectMapper.class);
//        String ratingsJson = "json";
//
//        when(mapper.readValue(anyString(), eq(TradieRating[].class)))
//                .thenReturn(mockedRatings.toArray(new TradieRating[0]));
//
//        mockMvc.perform(post("/my-renovations/job-details/rate-tradie")
//                .param("ratings", ratingsJson)
//                .param("jobId", "1")
//                .principal(principal)
//                .header("Referer", "http://localhost/somePage"))
//        .andExpect(status().is3xxRedirection());
//
//        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
//        Mockito.verify(quoteRepository).save(quoteCaptor.capture());
//
//        Quote quote = quoteCaptor.getValue();
//        Assertions.assertTrue(quote.getRated());
//    }
}
