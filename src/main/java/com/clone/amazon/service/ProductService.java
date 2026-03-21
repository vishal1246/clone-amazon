package com.clone.amazon.service;

import com.clone.amazon.dto.ProductRequest;
import com.clone.amazon.Product;
import com.clone.amazon.repository.ProductRepository;
import com.clone.amazon.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final SnowflakeIdGenerator idGenerator;
    private final ProductRepository productRepository;

    public Product createProduct(ProductRequest request) {
        Product product = new Product();
        product.setId(idGenerator.nextId());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());

        // Save to database and return the saved object (which will now have a Snowflake ID!)
        return productRepository.save(product);
    }
}