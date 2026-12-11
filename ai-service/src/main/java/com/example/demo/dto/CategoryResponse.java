package com.example.demo.dto;

public class CategoryResponse {

    private String category;

    public CategoryResponse(String category) {
        this.category = category;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}