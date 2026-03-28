package com.shopsphere.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardMetricsResponse {
    private long totalProducts;
    private long totalOrders;
    // Add real e-commerce metrics like revenue later
}
