package com.generalstore.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDTO {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String brand;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer quantity;
    private String imageUrl;
    private String unit;
    private String weight;
    private Integer stockQuantity;
}
