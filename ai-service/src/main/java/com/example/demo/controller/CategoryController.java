package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CategoryRequest;
import com.example.demo.dto.CategoryResponse;
import com.example.demo.service.OllamaService;

@RestController
@RequestMapping("/ai")
public class CategoryController {

    private final OllamaService ollamaService;

    public CategoryController(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @PostMapping("/categorize")
    public ResponseEntity<CategoryResponse> categorize(@RequestBody CategoryRequest req) {
        String category = ollamaService.categorize(req.getTitle());
        return ResponseEntity.ok(new CategoryResponse(category));
    }
}