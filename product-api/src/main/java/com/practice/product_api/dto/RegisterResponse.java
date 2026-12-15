package com.practice.product_api.dto;

public class RegisterResponse {

    private Long id;
    private String username;

    public RegisterResponse(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}