package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for expenses
 */
@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ValidationService validationService = new ValidationService();

    public static final String EXPENSE_COST_EMPTY = "Expense cost cannot be empty";
    public static final String EXPENSE_COST_INVALID = "Expense cost must be a positive number";
    public static final String EXPENSE_DESCRIPTION_EMPTY = "Expense description cannot be empty";
    public static final String EXPENSE_DESCRIPTION_TOO_LONG = "Expense description must be 512 characters or less";
    public static final String EXPENSE_DATE_INVALID_FORMAT = "Date is not in valid format, DD/MM/YYYY";
    public static final String EXPENSE_DATE_IN_FUTURE = "Date cannot be in the future";
    public static final String EXPENSE_DATE_INVALID_DATE = "Due date is not a valid date";

    @Autowired
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /**
     * Adds an expense object to storage
     * @param expense expense object being stored
     * @return
     */
    public Expense addExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    /**
     * Validates the attributes of an expense object
     * @param expense expense object being validated
     * @throws IllegalArgumentException if there is at least one invalid expense attribute
     */
    public void validateExpense(Expense expense) throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();

        if (validationService.stringEmpty(expense.getCost())) {
            errors.add(EXPENSE_COST_EMPTY);
        } else if (!validationService.correctExpenseCostFormat(expense.getCost())) {
            errors.add(EXPENSE_COST_INVALID);
        }
        if (validationService.stringEmpty(expense.getDescription())) {
            errors.add(EXPENSE_DESCRIPTION_EMPTY);
        } else if (!validationService.correctDescriptionLength(expense.getDescription())) {
            errors.add(EXPENSE_DESCRIPTION_TOO_LONG);
        }

        if (!validationService.correctDateFormat(expense.getDate())) {
            errors.add(EXPENSE_DATE_INVALID_FORMAT);
        } else {
            try {
                if (validationService.dateInTheFuture(expense.getDate())) {
                    errors.add(EXPENSE_DATE_IN_FUTURE);
                }
            } catch (ParseException e) {
                errors.add(EXPENSE_DATE_INVALID_DATE);
            }
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
    }

    /**
     * Goes through a string of all detected errors from the add expense form
     * and assigns an error message from the string to be displayed for each
     * field of the form
     * @param allErrorMessages String of all errors detected from the add expense form
     * @return List of error messages (one for each input field of the form) that will
     * be displayed on the form
     */
    public List<String> getErrorMessages(String allErrorMessages) {
        String expenseCostErrorMessage = "";
        if (allErrorMessages.contains(EXPENSE_COST_EMPTY)) {
            expenseCostErrorMessage = EXPENSE_COST_EMPTY;
        } else if (allErrorMessages.contains(EXPENSE_COST_INVALID)) {
            expenseCostErrorMessage = EXPENSE_COST_INVALID;
        }

        String expenseDescriptionErrorMessage = "";
        if (allErrorMessages.contains(EXPENSE_DESCRIPTION_EMPTY)) {
            expenseDescriptionErrorMessage = EXPENSE_DESCRIPTION_EMPTY;
        } else if (allErrorMessages.contains(EXPENSE_DESCRIPTION_TOO_LONG)) {
            expenseDescriptionErrorMessage = EXPENSE_DESCRIPTION_TOO_LONG;
        }

        String expenseDateErrorMessage = "";
        if (allErrorMessages.contains(EXPENSE_DATE_INVALID_FORMAT)) {
            expenseDateErrorMessage = EXPENSE_DATE_INVALID_FORMAT;
        }
        if (allErrorMessages.contains(EXPENSE_DATE_IN_FUTURE)) {
            expenseDateErrorMessage = EXPENSE_DATE_IN_FUTURE;
        }
        if (allErrorMessages.contains(EXPENSE_DATE_INVALID_DATE)) {
            expenseDateErrorMessage = EXPENSE_DATE_INVALID_DATE;
        }

        return List.of(expenseCostErrorMessage, expenseDescriptionErrorMessage, expenseDateErrorMessage);
    }
}
