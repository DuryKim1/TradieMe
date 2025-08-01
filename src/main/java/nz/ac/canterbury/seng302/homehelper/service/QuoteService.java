package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for helping with quotes
 */
@Service
public class QuoteService {
    private final QuoteRepository quoteRepository;

    @Autowired
    public QuoteService(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    /**
     * Saves the quote to the repository
     * @param quote A quote
     */
    public void addQuote(Quote quote) {
        quoteRepository.save(quote);
    }

    /**
     * Checks if the user has already quoted a job
     * @param user The user who is quoting a job
     * @param job The job the user is quoting
     * @return Returns true if the user has already quoted a job and false if not
     */
    public Boolean checkIfAlreadyQuoted(User user, Job job) {
        List<Quote> quotes = quoteRepository.findAllByUser(user);
        if (quotes.isEmpty()) {
            return false;
        }
        for (Quote quote : quotes) {
            if (quote.getJob().equals(job)) {
                return true;
            }
        }
        return false;
    }
}
