package com.clone.amazon.controller;

import com.clone.amazon.dto.UserRegistrationRequest;
import com.clone.amazon.dto.UserResponse;
import com.clone.amazon.service.UserService;
import com.clone.amazon.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tells Spring this class handles web requests and returns JSON
@RestController 
// Every endpoint in this file will start with this URL
@RequestMapping("/api/users") 
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        
        // 1. Pass the validated DTO to our Service to do the heavy lifting
        User savedUser = userService.registerUser(request);

        // 2. Map the highly sensitive Entity back to a safe Response DTO
        UserResponse response = new UserResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole().name()
        );

        // 3. Return a 201 Created status code along with the safe JSON
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}