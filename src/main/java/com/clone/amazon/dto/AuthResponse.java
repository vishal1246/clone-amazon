package com.clone.amazon.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token; // The JWT string
    private UserResponse user; // The safe user details for the React frontend
}