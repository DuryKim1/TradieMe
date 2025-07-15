package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.controller.account.RegistrationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Expense;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import nz.ac.canterbury.seng302.homehelper.service.ExpenseService;
import nz.ac.canterbury.seng302.homehelper.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
public class ExpenseFormController {
    Logger logger = LoggerFactory.getLogger(RegistrationFormController.class);

    private final ExpenseService expenseService;
    private final JobService jobService;

    @Autowired
    public ExpenseFormController(ExpenseService expenseService, JobService jobService) {
        this.expenseService = expenseService;
        this.jobService = jobService;
    }

    @GetMapping("/add-expense")
    public String getCreateExpenseForm(
            @RequestParam(name = "jobName") String jobName,
            @RequestParam(name = "jobId") long jobId,
            Model model) {
        logger.info("GET /add-expense");

        model.addAttribute("jobName", jobName);
        model.addAttribute("jobId", jobId);
        model.addAttribute("expenseCost", "");
        model.addAttribute("description", "");
        return "expenseFormTemplate";
    }

    @PostMapping("/add-expense")
    public String postCreateExpenseForm(
            @RequestParam(name = "jobName") String jobName,
            @RequestParam(name = "jobId") long jobId,
            @RequestParam(name = "expenseCost") String expenseCost,
            @RequestParam(name = "description") String description,
            Model model,
            Principal principal) {
        logger.info("POST /add-expense");

        try {
            Job job = jobService.getJobById(jobId);
            Expense expense = new Expense(expenseCost, description);
            expense.setJob(job);
            expenseService.validateExpense(expense);

            expenseService.addExpense(expense);
            return "redirect:/my-renovations";
        } catch (IllegalArgumentException e) {
            model.addAttribute("jobName", jobName);
            model.addAttribute("jobId", jobId);
            model.addAttribute("expenseCost", expenseCost);
            model.addAttribute("description", description);

            List<String> errorMessages= expenseService.getErrorMessages(e.getMessage());
            model.addAttribute("expenseCostErrorMessage", errorMessages.get(0));
            model.addAttribute("descriptionErrorMessage", errorMessages.get(1));

            return "expenseFormTemplate";
        }
    }
}
