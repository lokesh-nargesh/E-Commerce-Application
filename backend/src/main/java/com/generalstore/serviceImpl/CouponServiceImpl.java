package com.generalstore.serviceImpl;

import com.generalstore.dto.CouponDTO;
import com.generalstore.entity.Coupon;
import com.generalstore.entity.Enums;
import com.generalstore.exception.BadRequestException;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.CouponRepository;
import com.generalstore.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponRepository couponRepository;

    private CouponDTO convertToDTO(Coupon coupon) {
        CouponDTO dto = new CouponDTO();
        dto.setId(coupon.getId());
        dto.setCode(coupon.getCode());
        dto.setType(coupon.getType().name());
        dto.setValue(coupon.getValue());
        dto.setExpiryDate(coupon.getExpiryDate());
        dto.setMinOrderAmount(coupon.getMinOrderAmount());
        dto.setUsageLimit(coupon.getUsageLimit());
        dto.setTimesUsed(coupon.getTimesUsed());
        dto.setStatus(coupon.getStatus().name());
        return dto;
    }

    @Override
    public List<CouponDTO> getAllCoupons() {
        return couponRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CouponDTO createCoupon(CouponDTO couponDTO) {
        if (couponRepository.findByCode(couponDTO.getCode()).isPresent()) {
            throw new BadRequestException("Coupon with this code already exists");
        }

        Coupon coupon = new Coupon();
        coupon.setCode(couponDTO.getCode().toUpperCase());
        coupon.setType(Enums.CouponType.valueOf(couponDTO.getType().toUpperCase()));
        coupon.setValue(couponDTO.getValue());
        coupon.setExpiryDate(couponDTO.getExpiryDate());
        coupon.setMinOrderAmount(couponDTO.getMinOrderAmount());
        coupon.setUsageLimit(couponDTO.getUsageLimit());
        coupon.setTimesUsed(0);
        coupon.setStatus(Enums.CouponStatus.ACTIVE);

        Coupon saved = couponRepository.save(coupon);
        return convertToDTO(saved);
    }

    @Override
    public CouponDTO updateCoupon(Long id, CouponDTO couponDTO) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));

        coupon.setCode(couponDTO.getCode().toUpperCase());
        coupon.setType(Enums.CouponType.valueOf(couponDTO.getType().toUpperCase()));
        coupon.setValue(couponDTO.getValue());
        coupon.setExpiryDate(couponDTO.getExpiryDate());
        coupon.setMinOrderAmount(couponDTO.getMinOrderAmount());
        coupon.setUsageLimit(couponDTO.getUsageLimit());
        if (couponDTO.getStatus() != null) {
            coupon.setStatus(Enums.CouponStatus.valueOf(couponDTO.getStatus().toUpperCase()));
        }

        Coupon saved = couponRepository.save(coupon);
        return convertToDTO(saved);
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        couponRepository.delete(coupon);
    }

    @Override
    public CouponDTO validateCoupon(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCodeAndStatus(code.toUpperCase(), Enums.CouponStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or inactive coupon code"));

        if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Coupon has expired");
        }

        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount of Rs. " + coupon.getMinOrderAmount() + " required to use this coupon.");
        }

        if (coupon.getTimesUsed() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon usage limit has been reached");
        }

        return convertToDTO(coupon);
    }
}
