package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class QuoteServiceTest {

    @Mock
    QuoteRepository quoteRepository;

    @InjectMocks
    QuoteService quoteService;

    @Test
    public void checkIfAlreadyQuoted_HasQuoted_ReturnTrue() {
        Quote quote = new Quote("250", "2d", "jane@example.com", "0123456789", "Desc");
        User user = new User("Jane", "Doe", "jane@example.com", "Pass", null, null);
        Job job = new Job("Example", "Desc", "11/10/25", "12/10/25");
        quote.setUser(user);
        quote.setJob(job);
        List<Quote> quotes = new ArrayList<>();
        quotes.add(quote);
        when(quoteRepository.findAllByUser(any())).thenReturn(quotes);
        Assertions.assertTrue(quoteService.checkIfAlreadyQuoted(user, job));
    }

    @Test
    public void checkIfAlreadyQuoted_HasNotQuotes_ReturnFalse() {
        User user = new User("Jane", "Doe", "jane@example.com", "Pass", null, null);
        Job job = new Job("Example", "Desc", "11/10/25", "12/10/25");
        when(quoteRepository.findAllByUser(any())).thenReturn(new ArrayList<Quote>());
        Assertions.assertFalse(quoteService.checkIfAlreadyQuoted(user, job));
    }
}
