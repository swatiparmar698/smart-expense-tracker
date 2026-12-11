package com.example.demo.dto;

public class CategoryRequest {

    private String title;

    public CategoryRequest() {
    }

    public CategoryRequest(String title) {
        this.title = title;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
}