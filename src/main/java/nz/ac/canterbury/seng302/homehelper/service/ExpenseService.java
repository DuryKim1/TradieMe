package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ValidationService validationService = new ValidationService();

    public static final String EXPENSE_DESCRIPTION_EMPTY = "Expense description cannot be empty";

    @Autowired
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense addExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    public void validateExpense(Expense expense) throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();

        if (validationService.stringEmpty(expense.getDescription())) {
            errors.add(EXPENSE_DESCRIPTION_EMPTY);
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
    }

    public List<String> getErrorMessages(String allErrorMessages) {
        String expenseDescriptionErrorMessage = "";
        if (allErrorMessages.contains(EXPENSE_DESCRIPTION_EMPTY)) {
            expenseDescriptionErrorMessage = EXPENSE_DESCRIPTION_EMPTY;
        }

        return List.of(expenseDescriptionErrorMessage);
    }
}
