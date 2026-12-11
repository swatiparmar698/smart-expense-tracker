package com.example.demo.listener;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ExpenseListener {

    @KafkaListener(topics = "expense-events", groupId = "notification-group")
    public void onExpense(String message) {
        System.out.println("NOTIFICATION RECEIVED: " + message);
    }
    @KafkaListener(topics = "budget-alerts", groupId = "notification-group")
    public void onBudgetAlert(String message) {
        String[] parts = message.split("\\|");
        System.out.println("BUDGET ALERT for " + parts[0]
                + ": spent " + parts[1] + " this month, limit is " + parts[2]);
    }
}