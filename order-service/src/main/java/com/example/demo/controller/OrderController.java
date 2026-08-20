package com.example.demo.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Autowired(required = false)
    private RestTemplate restTemplate;

    // 9. POST CART ITEM
    @PostMapping("/api/orders/cart")
    public ResponseEntity<Map<String, Object>> addToCart(@RequestBody Map<String, Object> request) {
        log.info("Adding product ID {} to cart", request.get("productId"));
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("cartItem", request);
        return ResponseEntity.ok(response);
    }

    // 10. GET CART SUMMARY BY USER ID
    @GetMapping("/api/orders/cart/{userId}")
    public ResponseEntity<Map<String, Object>> getCart(@PathVariable String userId) {
        log.info("Fetching cart summary for user ID: {}", userId);
        Map<String, Object> cart = new HashMap<>();
        cart.put("userId", userId);
        cart.put("itemCount", 2);
        cart.put("totalPrice", 179.98);
        return ResponseEntity.ok(cart);
    }

    // 11. CHECKOUT (With Circuit Breaker Fallback & RabbitMQ Event)
    @PostMapping("/api/orders/checkout")
    @CircuitBreaker(name = "catalogService", fallbackMethod = "catalogFallback")
    public ResponseEntity<Map<String, Object>> checkout(@RequestBody Map<String, Object> request) {
        log.info("Initiating checkout process...");

        // Inter-service call check to Catalog Service
        String catalogUrl = "http://catalog-service/api/catalog/products/1";
        log.info("Calling Catalog Service at {}", catalogUrl);
        if (restTemplate != null) {
            restTemplate.getForObject(catalogUrl, String.class);
        }

        // Publish event to RabbitMQ
        Map<String, Object> event = new HashMap<>();
        event.put("orderId", 1001L);
        event.put("userId", request.getOrDefault("userId", "user123"));
        event.put("status", "PENDING");
        event.put("totalAmount", 179.98);

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend("shopsphere.direct", "order.routing.key", event);
            log.info("Published ORDER_PLACED event to RabbitMQ Exchange 'shopsphere.direct'");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", 1001L);
        response.put("status", "PENDING");
        response.put("message", "Order placed successfully!");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Circuit Breaker Fallback Method
    public ResponseEntity<Map<String, Object>> catalogFallback(Map<String, Object> request, Throwable t) {
        log.warn("Circuit Breaker Triggered! Fallback method executed due to: {}", t.getMessage());
        Map<String, Object> fallbackResponse = new HashMap<>();
        fallbackResponse.put("orderId", -1L);
        fallbackResponse.put("status", "DEGRADED");
        fallbackResponse.put("message", "Catalog Service is currently unavailable. Order queued via fallback.");
        return ResponseEntity.ok(fallbackResponse);
    }

    // 12. GET ORDER BY ID
    @GetMapping("/api/orders/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        log.info("Fetching order details for ID: {}", id);
        Map<String, Object> order = new HashMap<>();
        order.put("id", id);
        order.put("userId", "user123");
        order.put("totalPrice", 179.98);
        order.put("status", "CONFIRMED");
        return ResponseEntity.ok(order);
    }
}