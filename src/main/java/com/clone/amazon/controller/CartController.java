package com.clone.amazon.controller;

import com.clone.amazon.dto.CartItemResponse;
import com.clone.amazon.dto.CartRequest;
import com.clone.amazon.User;
import com.clone.amazon.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Helper method to grab the VIP badge from Spring Security
    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    // POST /api/cart -> Add an item to the cart
    @PostMapping
    public ResponseEntity<String> addToCart(@Valid @RequestBody CartRequest request) {
        User currentUser = getAuthenticatedUser();
        cartService.addToCart(currentUser, request);
        return ResponseEntity.ok("Product successfully added to cart");
    }

    // GET /api/cart -> View the entire cart and subtotal
    @GetMapping
    public ResponseEntity<List<CartItemResponse>> viewCart() {
        User currentUser = getAuthenticatedUser();
        List<CartItemResponse> cart = cartService.getUserCart(currentUser);
        return ResponseEntity.ok(cart);
    }
}