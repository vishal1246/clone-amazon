package com.clone.amazon.service;

import com.clone.amazon.dto.CartItemResponse;
import com.clone.amazon.dto.CartRequest;
import com.clone.amazon.CartItem;
import com.clone.amazon.Product;
import com.clone.amazon.User;
import com.clone.amazon.repository.CartItemRepository;
import com.clone.amazon.repository.ProductRepository;
import com.clone.amazon.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final SnowflakeIdGenerator idGenerator;
    @Transactional
    public void addToCart(User user, CartRequest request) {
        // 1. Verify the product exists
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // 2. Check if we have enough stock in the warehouse
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock available. Only " + product.getStockQuantity() + " left.");
        }

        // 3. Check if this exact product is already sitting in the user's cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId());

        if (existingItem.isPresent()) {
            // Update the quantity of the existing cart item
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();

            if (newQuantity > product.getStockQuantity()) {
                throw new IllegalArgumentException("Cannot add more to cart. Exceeds available stock.");
            }

            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        } else {
            // Create a brand new cart item row
            CartItem newItem = new CartItem();
            newItem.setId(idGenerator.nextId());
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            cartItemRepository.save(newItem);
        }
    }

    // Fetch the user's entire cart and safely map it to our DTO
    public List<CartItemResponse> getUserCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());

        return cartItems.stream().map(item -> {
            Product product = item.getProduct();
            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            
            return new CartItemResponse(
                    item.getId(),
                    product.getId(),
                    product.getName(),
                    product.getImageUrl(),
                    item.getQuantity(),
                    product.getPrice(),
                    subTotal
            );
        }).collect(Collectors.toList());
    }
}