package com.shopsphere.catalog.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    // 5. GET ALL / SEARCH PRODUCTS
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category) {
        log.info("Fetching products with search: {}, category: {}", search, category);
        List<Map<String, Object>> products = new ArrayList<>();
        
        Map<String, Object> p1 = new HashMap<>();
        p1.put("id", 1L);
        p1.put("name", "Wireless Headphones");
        p1.put("price", 99.99);
        p1.put("category", "Electronics");
        products.add(p1);

        Map<String, Object> p2 = new HashMap<>();
        p2.put("id", 2L);
        p2.put("name", "Running Shoes");
        p2.put("price", 79.99);
        p2.put("category", "Footwear");
        products.add(p2);

        return ResponseEntity.ok(products);
    }

    // 6. GET PRODUCT BY ID (Target for Circuit Breaker)
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        log.info("Fetching product details for ID: {}", id);
        Map<String, Object> product = new HashMap<>();
        product.put("id", id);
        product.put("name", "Sample Product #" + id);
        product.put("price", 49.99);
        product.put("stock", 100);
        return ResponseEntity.ok(product);
    }

    // 7. CREATE PRODUCT
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProduct(@RequestBody Map<String, Object> request) {
        log.info("Creating product: {}", request.get("name"));
        Map<String, Object> product = new HashMap<>(request);
        product.put("id", 101L);
        product.put("status", "CREATED");
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    // 8. UPDATE PRODUCT
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        log.info("Updating product ID: {}", id);
        Map<String, Object> updatedProduct = new HashMap<>(request);
        updatedProduct.put("id", id);
        updatedProduct.put("status", "UPDATED");
        return ResponseEntity.ok(updatedProduct);
    }
}