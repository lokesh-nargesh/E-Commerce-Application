package com.generalstore.service;

import com.generalstore.dto.CouponDTO;
import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    List<CouponDTO> getAllCoupons();
    CouponDTO createCoupon(CouponDTO couponDTO);
    CouponDTO updateCoupon(Long id, CouponDTO couponDTO);
    void deleteCoupon(Long id);
    CouponDTO validateCoupon(String code, BigDecimal orderAmount);
}
