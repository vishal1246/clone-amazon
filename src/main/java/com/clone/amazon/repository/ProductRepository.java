package com.clone.amazon.repository;

import com.clone.amazon.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // FIX: Using Pageable to prevent OutOfMemoryErrors when searching
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
}