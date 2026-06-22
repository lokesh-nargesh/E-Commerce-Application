package com.generalstore.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTOs {

    @Data
    public static class OrderRequestDTO {
        private Long addressId;
        private String couponCode;
        private String paymentMethod; // COD, CARD, UPI
        
        // Mock Payment details
        private String upiId;
        private String cardNumber;
        private String cvv;
        private String expiryDate;
    }

    @Data
    public static class OrderItemResponseDTO {
        private Long id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
        private String unit;
        private String weight;
        private String imageUrl;
    }

    @Data
    public static class OrderResponseDTO {
        private Long id;
        private String status;
        private BigDecimal subtotal;
        private BigDecimal discount;
        private BigDecimal deliveryCharge;
        private BigDecimal tax;
        private BigDecimal finalAmount;
        private String couponCode;
        private String paymentMethod;
        private String paymentStatus;
        private LocalDateTime createdDate;
        private AddressDTO shippingAddress;
        private List<OrderItemResponseDTO> items;
    }
}
