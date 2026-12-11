package com.example.demo.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Budget;
import com.example.demo.repository.BudgetRepository;

@RestController
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetRepository repo;

    public BudgetController(BudgetRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<Budget> setBudget(@RequestBody Budget req,
                                            Authentication authentication) {
        String email = authentication.getName();

        Budget budget = repo.findByUserEmail(email).orElse(new Budget());
        budget.setUserEmail(email);
        budget.setMonthlyLimit(req.getMonthlyLimit());

        return ResponseEntity.ok(repo.save(budget));
    }

    @GetMapping
    public ResponseEntity<?> getBudget(Authentication authentication) {
        Optional<Budget> budget = repo.findByUserEmail(authentication.getName());

        if (budget.isEmpty()) {
            return ResponseEntity.status(404).body("Budget not set");
        }
        return ResponseEntity.ok(budget.get());
    }
}