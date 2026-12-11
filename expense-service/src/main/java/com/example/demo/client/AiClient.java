package com.example.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.CategoryRequest;
import com.example.demo.dto.CategoryResponse;

@FeignClient(name = "ai-service")
public interface AiClient {

    @PostMapping("/ai/categorize")
    CategoryResponse categorize(@RequestBody CategoryRequest request);
}