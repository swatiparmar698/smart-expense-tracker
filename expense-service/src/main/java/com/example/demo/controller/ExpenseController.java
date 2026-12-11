package com.example.demo.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.client.AiClient;
import com.example.demo.dto.CategoryRequest;
import com.example.demo.dto.CategoryResponse;
import com.example.demo.model.Budget;
import com.example.demo.model.Expense;
import com.example.demo.repository.BudgetRepository;
import com.example.demo.repository.ExpenseRepository;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseRepository repo;
    private final BudgetRepository budgetRepo;
    private final AiClient aiClient;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public ExpenseController(ExpenseRepository repo, BudgetRepository budgetRepo,
                             AiClient aiClient,
                             KafkaTemplate<String, String> kafkaTemplate) {
        this.repo = repo;
        this.budgetRepo = budgetRepo;
        this.aiClient = aiClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping
    public ResponseEntity<Expense> addExpense(@RequestBody Expense expense,
                                              Authentication authentication) {

        if (expense.getCategory() == null || expense.getCategory().isBlank()) {
            try {
                CategoryResponse res = aiClient.categorize(new CategoryRequest(expense.getTitle()));
                expense.setCategory(res.getCategory());
            } catch (Exception e) {
                System.out.println("AI service error: " + e.getMessage());
                expense.setCategory("Other");
            }
        }

        String email = authentication.getName();

        expense.setId(null);
        expense.setUserEmail(email);

        if (expense.getDate() == null) {
            expense.setDate(LocalDate.now());
        }

        Expense saved = repo.save(expense);

        try {
            String message = saved.getUserEmail() + "|" + saved.getTitle() + "|"
                    + saved.getAmount() + "|" + saved.getCategory();
            kafkaTemplate.send("expense-events", message);
        } catch (Exception e) {
            System.out.println("Kafka error: " + e.getMessage());
        }

        checkBudget(saved);

        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Expense>> myExpenses(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(repo.findByUserEmail(email));
    }

    private void checkBudget(Expense saved) {
        try {
            String email = saved.getUserEmail();

            Optional<Budget> optionalBudget = budgetRepo.findByUserEmail(email);
            if (optionalBudget.isEmpty()) {
                return;
            }
            double limit = optionalBudget.get().getMonthlyLimit();

            YearMonth thisMonth = YearMonth.from(saved.getDate());
            double total = 0;
            for (Expense e : repo.findByUserEmail(email)) {
                if (e.getDate() != null && YearMonth.from(e.getDate()).equals(thisMonth)) {
                    total += e.getAmount();
                }
            }

            if (total > limit) {
                String alert = email + "|" + total + "|" + limit;
                kafkaTemplate.send("budget-alerts", alert);
            }
        } catch (Exception e) {
            System.out.println("Budget check error: " + e.getMessage());
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(@PathVariable Long id,
                                           @RequestBody Expense req,
                                           Authentication authentication) {
        Optional<Expense> found = repo.findById(id);
        if (found.isEmpty() || !found.get().getUserEmail().equals(authentication.getName())) {
            return ResponseEntity.status(404).body("Expense not found");
        }

        Expense expense = found.get();
        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            expense.setTitle(req.getTitle());
        }
        if (req.getAmount() > 0) {
            expense.setAmount(req.getAmount());
        }
        if (req.getCategory() != null && !req.getCategory().isBlank()) {
            expense.setCategory(req.getCategory());
        }
        if (req.getDate() != null) {
            expense.setDate(req.getDate());
        }
        return ResponseEntity.ok(repo.save(expense));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(@PathVariable Long id,
                                                Authentication authentication) {
        Optional<Expense> found = repo.findById(id);
        if (found.isEmpty() || !found.get().getUserEmail().equals(authentication.getName())) {
            return ResponseEntity.status(404).body("Expense not found");
        }
        repo.delete(found.get());
        return ResponseEntity.ok("Expense deleted");
    }
}