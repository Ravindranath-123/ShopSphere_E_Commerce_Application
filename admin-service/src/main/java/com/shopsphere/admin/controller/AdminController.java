package com.shopsphere.admin.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    // 13. DASHBOARD METRICS
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        log.info("Fetching admin dashboard KPI stats...");
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalProducts", 120);
        dashboard.put("totalOrders", 450);
        dashboard.put("totalRevenue", 15480.00);
        dashboard.put("status", "HEALTHY");
        return ResponseEntity.ok(dashboard);
    }

    // 14. UPDATE ORDER STATUS
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.getOrDefault("status", "SHIPPED");
        log.info("Updating order ID {} status to {}", id, status);
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", id);
        response.put("newStatus", status);
        response.put("message", "Order status updated successfully");
        return ResponseEntity.ok(response);
    }

    // 15. SALES REPORTS
    @GetMapping("/reports/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        log.info("Generating sales analytics report from {} to {}", start, end);
        Map<String, Object> report = new HashMap<>();
        report.put("startDate", start != null ? start : "2026-01-01");
        report.put("endDate", end != null ? end : "2026-08-01");
        report.put("totalSalesCount", 320);
        report.put("totalRevenue", 12450.50);
        return ResponseEntity.ok(report);
    }
}
