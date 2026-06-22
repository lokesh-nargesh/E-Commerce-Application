package com.generalstore.repository;

import com.generalstore.entity.Coupon;
import com.generalstore.entity.Enums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCodeAndStatus(String code, Enums.CouponStatus status);
    Optional<Coupon> findByCode(String code);
}
