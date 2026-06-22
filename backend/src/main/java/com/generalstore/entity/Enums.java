package com.generalstore.entity;

public class Enums {
    public enum UserRole {
        CUSTOMER,
        ADMIN
    }

    public enum UserStatus {
        ACTIVE,
        INACTIVE
    }

    public enum ProductStatus {
        ACTIVE,
        INACTIVE
    }

    public enum CouponType {
        PERCENTAGE,
        FLAT
    }

    public enum CouponStatus {
        ACTIVE,
        INACTIVE
    }

    public enum OrderStatus {
        PENDING,
        CONFIRMED,
        PACKING,
        SHIPPED,
        OUT_FOR_DELIVERY,
        DELIVERED,
        CANCELLED,
        RETURNED,
        REFUNDED
    }

    public enum PaymentMethod {
        COD,
        CARD,
        UPI
    }

    public enum PaymentStatus {
        PENDING,
        SUCCESS,
        FAILED,
        REFUNDED
    }

    public enum NotificationType {
        ORDER,
        PROMO,
        STOCK
    }
}
