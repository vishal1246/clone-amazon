package com.clone.amazon.repository;

import com.clone.amazon.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // We return Optional to avoid NullPointerExceptions if the user isn't found
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}