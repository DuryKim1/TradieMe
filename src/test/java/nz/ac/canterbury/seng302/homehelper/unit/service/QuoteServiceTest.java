package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.repository.QuoteRepository;
import nz.ac.canterbury.seng302.homehelper.service.QuoteService;
import nz.ac.canterbury.seng302.homehelper.service.ValidationService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

public class QuoteServiceTest {
    @Mock
    public QuoteRepository quoteRepository;
    @Mock
    public ValidationService validationService;
    public final QuoteService quoteService = new QuoteService(quoteRepository, validationService);

    public static final String QUOTE_PRICE_EMPTY = "Quote price cannot be empty";
    public static final String QUOTE_PRICE_INVALID = "Quote price must only include positive numbers, including decimal point numbers";
    public static final String QUOTE_PRICE_TOO_LONG = "Quote price must be 15 characters or less";
    public static final String QUOTE_TIME_NON_NUMERIC = "Estimated time must not be empty and must be numeric";
    public static final String QUOTE_DESCRIPTION_EMPTY = "Quote description cannot be empty";
    public static final String QUOTE_DESCRIPTION_OVER_512_CHARS = "Quote description must be 512 characters or less";
    public static final String CONTACT_DETAILS_EMPTY = "Contact details cannot both be empty";
    public static final String EMAIL_INVALID = "Email address must be in the form 'jane@doe.nz'";
    public static final String PHONE_NUMBER_INVALID = "Email address must be in the form 'jane@doe.nz'";

    @Test
    public void getErrorMessages_AllEmptyErrorsMessages_ReturnsTrue() {
        String testAllErrorMessages = QUOTE_PRICE_EMPTY + QUOTE_TIME_NON_NUMERIC + QUOTE_DESCRIPTION_EMPTY + CONTACT_DETAILS_EMPTY;
        Assertions.assertEquals(List.of(QUOTE_PRICE_EMPTY, QUOTE_TIME_NON_NUMERIC, QUOTE_DESCRIPTION_EMPTY,
                CONTACT_DETAILS_EMPTY, ""), quoteService.getErrorMessages(testAllErrorMessages));
    }

    @Test
    public void getErrorMessages_AllInvalidErrorMessages_ReturnsTrue() {
        String testAllErrorMessages = QUOTE_PRICE_INVALID + QUOTE_TIME_NON_NUMERIC + QUOTE_DESCRIPTION_OVER_512_CHARS + EMAIL_INVALID + PHONE_NUMBER_INVALID;
        Assertions.assertEquals(List.of(QUOTE_PRICE_INVALID, QUOTE_TIME_NON_NUMERIC, QUOTE_DESCRIPTION_OVER_512_CHARS,
                EMAIL_INVALID, PHONE_NUMBER_INVALID), quoteService.getErrorMessages(testAllErrorMessages));
    }

    @Test
    public void getErrorMessages_OnlyQuotePriceTooLong_ReturnsTrue() {
        String testAllErrorMessages = QUOTE_PRICE_TOO_LONG;
        Assertions.assertEquals(List.of(QUOTE_PRICE_TOO_LONG, "", "", "", ""), quoteService.getErrorMessages(testAllErrorMessages));
    }
}
