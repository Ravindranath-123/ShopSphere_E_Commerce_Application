package com.shopsphere.auth.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    // 1. SIGNUP
    @PostMapping("/api/auth/signup")
    public ResponseEntity<Map<String, String>> signup(@RequestBody Map<String, String> request) {
        log.info("Processing signup for email: {}", request.get("email"));
        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("email", request.getOrDefault("email", "user@example.com"));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. LOGIN
    @PostMapping("/api/auth/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        log.info("Processing login for email: {}", request.get("email"));
        Map<String, String> response = new HashMap<>();
        response.put("token", "jwt-token-sample");
        response.put("status", "SUCCESS");
        return ResponseEntity.ok(response);
    }

    // 3. GET USER PROFILE
    @GetMapping("/api/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserProfile(@PathVariable Long id) {
        log.info("Fetching profile for user ID: {}", id);
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("name", "John Doe");
        user.put("email", "john@example.com");
        user.put("role", "CUSTOMER");
        return ResponseEntity.ok(user);
    }

    // 4. UPDATE USER PROFILE
    @PutMapping("/api/users/{id}")
    public ResponseEntity<Map<String, Object>> updateUserProfile(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        log.info("Updating profile for user ID: {}", id);
        Map<String, Object> updatedUser = new HashMap<>(request);
        updatedUser.put("id", id);
        updatedUser.put("status", "UPDATED");
        return ResponseEntity.ok(updatedUser);
    }
}