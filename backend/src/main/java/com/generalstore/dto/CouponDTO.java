package com.generalstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CouponDTO {
    private Long id;

    @NotBlank(message = "Coupon code is required")
    private String code;

    @NotBlank(message = "Coupon type is required (PERCENTAGE or FLAT)")
    private String type;

    @NotNull(message = "Value is required")
    private BigDecimal value;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    private BigDecimal minOrderAmount = BigDecimal.ZERO;
    private Integer usageLimit = 1;
    private Integer timesUsed;
    private String status;
}
