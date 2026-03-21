package com.clone.amazon.controller;

import com.clone.amazon.dto.AuthResponse;
import com.clone.amazon.dto.LoginRequest;
import com.clone.amazon.dto.UserResponse;
import com.clone.amazon.User;
import com.clone.amazon.repository.UserRepository;
import com.clone.amazon.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        
        // 1. Fetch the user from the database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        // 2. Verify the password behaviour mathematically
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // 3. Credentials are correct! Generate the VIP badge.
        String token = jwtService.generateToken(user);

        // 4. Package the safe data to send back to React
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name()
        );

        // Return a 200 OK with the token and user details
        return ResponseEntity.ok(new AuthResponse(token, userResponse));
    }
}