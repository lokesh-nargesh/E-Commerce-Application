package com.generalstore.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class DashboardDTO {
    private long totalCustomers;
    private long totalProducts;
    private long totalOrders;
    private BigDecimal totalRevenue;
    private List<ProductDTO> lowStockProducts;
    private List<OrderDTOs.OrderResponseDTO> recentOrders;
    private Map<String, BigDecimal> monthlySales; // Month name -> Revenue
}
