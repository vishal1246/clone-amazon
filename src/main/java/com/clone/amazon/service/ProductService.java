package com.clone.amazon.service;

import com.clone.amazon.dto.ProductRequest;
import com.clone.amazon.Product;
import com.clone.amazon.repository.ProductRepository;
import com.clone.amazon.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.clone.amazon.dto.ProductResponse;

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
    public Page<ProductResponse> getAllProducts(int pageNo, int pageSize) {
        // 1. Create the pagination request
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        // 2. Fetch only that specific page from the database
        Page<Product> productPage = productRepository.findAll(pageable);
        // 3. Convert the safe Page<Product> into a highly secure Page<ProductResponse>
        return productPage.map(product -> new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory(), // Check your getter name, it might be getCategory()
                product.getImageUrl()
        ));
    }
}