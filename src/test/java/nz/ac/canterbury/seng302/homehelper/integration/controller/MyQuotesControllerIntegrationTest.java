package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.quote.MyQuotesController;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.JobRepository;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class MyQuotesControllerIntegrationTest {
    @Autowired
    private MyQuotesController myQuotesController;
    @MockBean
    private QuoteService quoteService;
    @Autowired
    private JobService jobService;
    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private UserService userService;
    @MockBean
    private QuoteRepository quoteRepository;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @MockBean
    private JobRepository jobRepository;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private Principal principal;
    private MockMvc mockMvc;

    private List<Quote> quotes;
    private List<RenovationRecord> records;
    private List<Job> jobs;
    private User user;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(myQuotesController).build();
        user = new User("Jane", "Doe", "jane@doe.nz", "P4$$word", null, null);
        user.setId(1L);
        Quote quote1 = new Quote("1", "10", "jane@doe.nz", "123456", "Hi");
        quote1.setId(1L);
        Quote quote2 = new Quote("2", "10", "jane@doe.nz", "123456", "Hi");
        quote2.setId(2L);
        Quote quote3 = new Quote("3", "10", "jane@doe.nz", "123456", "Hi");
        quote3.setId(3L);
        Quote quote4 = new Quote("4", "10", "jane@doe.nz", "123456", "Hi");
        quote4.setId(4L);
        Quote quote5 = new Quote("5", "10", "jane@doe.nz", "123456", "Hi");
        quote5.setId(5L);
        RenovationRecord record = new RenovationRecord("Record", "Record", List.of(), "jane@doe.nz");
        Job job = new Job("Job", "Job", null, null);
        job.setId(1L);
        quotes = List.of(quote1, quote2, quote3, quote4, quote5);
        jobs = List.of(job);
        record.setJobs(jobs);
        records = List.of(record);
        when(userRepository.findByEmailContainingIgnoreCase(any())).thenReturn(user);
        when(renovationRecordRepository.findRenovationRecordsByEmail(any())).thenReturn(records);

        Random rand = new Random();
        for (int i = 1; i <= 100; i++) {
            try {
                Quote q = new Quote("" + rand.nextInt(1, 100), "" + rand.nextInt(1, 24), user.getEmail(), "123456", "Quote");
                q.setJob(jobService.getJobById(2));
                q.setUser(user);
                q.setStatus(List.of("Pending", "Accepted", "Rejected").get(rand.nextInt(0,3)));
                quotes.add(q);
            } catch (Exception e) {}
        }
    }

    @Test
    public void getMyQuotesPage_SentAndReceivedQuotesExist_QuotesShownOnPage() throws Exception {
        mockMvc.perform(get("/my-quotes")
                    .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("myQuotesTemplate"))
                .andExpect(model().attributeExists("sentQuotes"))
                .andExpect(model().attributeExists("receivedQuotes"));
    }

    @ParameterizedTest
    @CsvSource({
            "Pending",
            "Accepted",
            "Rejected"
    })
    public void getMyQuotesPage_FilterByStatus_AllQuotesHaveGivenStatus(String status) throws Exception {
        when(principal.getName()).thenReturn(user.getEmail());
        MvcResult mvcResult = mockMvc.perform(get("/my-quotes")
                        .param("status", status)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("myQuotesTemplate"))
                .andReturn();

        List<Quote> quotes = (List<Quote>) mvcResult.getModelAndView().getModel().get("sentQuotes");
        Assertions.assertNotNull(quotes);
        for (Quote quote : quotes) {
            Assertions.assertEquals(status.toLowerCase(), quote.getStatus().toLowerCase());
        }
    }

    @Test
    public void postMyQuotesPage_RetractedQuotesGetRemoved() throws Exception {
        List<Quote> quotesList = new ArrayList<>(quotes);
        Quote quote = quotes.get(1);
        String status = "accepted";
        when(principal.getName()).thenReturn(user.getEmail());
        when(userService.getUser(user.getEmail())).thenReturn(user);
        when(quoteService.getAllQuotes()).thenReturn(quotesList);
        when(quoteService.getQuote(user.getEmail(), status, quote.getId())).thenReturn(quote);
        doAnswer(invocation -> {
            Quote q = invocation.getArgument(0);
            quotesList.remove(q);
            return null;
        }).when(quoteService).retractQuote(any(Quote.class));
        mockMvc.perform(post("/my-quotes")
                .param("quoteId", String.valueOf(quote.getId()))
                .param("status", status)
                .principal(principal))
                .andExpect(status().is3xxRedirection());

        Assertions.assertFalse(quotesList.contains(quote));
    }

    @Test
    public void postMyQuotesPage_StatusRemainsAfterQuoteRemoval() throws Exception {
        List<Quote> quotesList = new ArrayList<>(quotes);
        Quote quote = quotes.get(3);
        String status = "pending";
        when(principal.getName()).thenReturn(user.getEmail());
        when(userService.getUser(user.getEmail())).thenReturn(user);
        when(quoteService.getAllQuotes()).thenReturn(quotesList);
        when(quoteService.getQuote(user.getEmail(), status, quote.getId())).thenReturn(quote);
        doAnswer(invocation -> {
            Quote q = invocation.getArgument(0);
            quotesList.remove(q);
            return null;
        }).when(quoteService).retractQuote(any(Quote.class));
        mockMvc.perform(post("/my-quotes")
                        .param("quoteId", String.valueOf(quote.getId()))
                        .param("status", status)
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/my-quotes?status=" + status));

    }

//    @Test
//    public void rejectQuotesTest() throws Exception {
//        when(quoteRepository.findById(1L)).thenReturn(Optional.ofNullable(quotes.getFirst()));
//        System.out.println(quotes.getFirst());
//        MvcResult mvcResult = mockMvc.perform(post("/reject-quote")
//                        .param("quoteId", "1")
//                        .principal(principalJohn))
//                .andExpect(view().name("redirect:/my-quotes"))
//                .andReturn();
//
//        List<Quote> receivedQuotes = (List<Quote>) mvcResult.getModelAndView().getModel().get("receivedQuotes");
//        Quote quote = receivedQuotes.getFirst();
////        ArgumentCaptor<Quote> quoteCaptor = ArgumentCaptor.forClass(Quote.class);
////        Mockito.verify(quoteRepository).save();
//
////        Quote quote = quoteCaptor.getValue();
//        Assertions.assertEquals("rejected", quote.getStatus().toLowerCase());
//    }
}
