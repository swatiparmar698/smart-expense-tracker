package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OllamaService {

    private static final List<String> CATEGORIES = List.of(
            "Food", "Travel", "Bills", "Shopping", "Entertainment", "Health", "Other");

    private final RestClient restClient = RestClient.create();

    @Value("${ollama.url}")
    private String url;

    @Value("${ollama.model}")
    private String model;

    public String categorize(String title) {
        String prompt = "You are an expense categorizer. "
                + "Categories: Food, Travel, Bills, Shopping, Entertainment, Health, Other.\n"
                + "Examples:\n"
                + "Swiggy 300 -> Food\n"
                + "Uber 150 -> Travel\n"
                + "Electricity bill 1200 -> Bills\n"
                + "Amazon 999 -> Shopping\n"
                + "Reply with only the category name.\n"
                + "Expense: " + title + " ->";

        Map<String, Object> body = Map.of(
                "model", model,
                "prompt", prompt,
                "stream", false);

        try {
            Map<?, ?> res = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            String answer = String.valueOf(res.get("response")).trim().toLowerCase();

            for (String c : CATEGORIES) {
                if (answer.contains(c.toLowerCase())) {
                    return c;
                }
            }
            return "Other";
        } catch (Exception e) {
            System.out.println("Ollama error: " + e.getMessage());
            return "Other";
        }
    }
}