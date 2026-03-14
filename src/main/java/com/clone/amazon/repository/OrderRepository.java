package com.clone.amazon.repository;

import com.clone.amazon.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // For the "My Orders" page on the frontend
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}