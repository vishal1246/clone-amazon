package com.clone.amazon.service;

import com.clone.amazon.repository.UserRepository;

import com.clone.amazon.dto.UserRegistrationRequest;
import com.clone.amazon.User;
import com.clone.amazon.UserRole;
import com.clone.amazon.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor // Lombok generates a constructor for our 'final' fields automatically
public class UserService {

    private final UserRepository userRepository;
    private final SnowflakeIdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;

    // @Transactional ensures that if the database fails halfway through, 
    // it rolls back the entire operation so we don't get corrupt, half-saved data.
    @Transactional
    public User registerUser(UserRegistrationRequest request) {
        
        // 1. Check if the user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("A user with this email already exists.");
        }

        // 2. Create a new User Entity
        User newUser = new User();
        
        // 3. Generate and assign our distributed Snowflake ID
        newUser.setId(idGenerator.nextId());
        
        // 4. Map the safe data from the DTO to the Entity
        newUser.setEmail(request.getEmail());
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        
        // 5. Secure the password! NEVER save request.getPassword() directly.
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        newUser.setPasswordHash(hashedPassword);
        
        // 6. Enforce default role (extra layer of security beyond the entity default)
        newUser.setRole(UserRole.USER);

        // 7. Save to the database
        return userRepository.save(newUser);
    }
}