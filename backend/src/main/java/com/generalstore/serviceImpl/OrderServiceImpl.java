package com.generalstore.serviceImpl;

import com.generalstore.dto.AddressDTO;
import com.generalstore.dto.OrderDTOs;
import com.generalstore.entity.*;
import com.generalstore.exception.BadRequestException;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.*;
import com.generalstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private OrderDTOs.OrderResponseDTO convertToResponseDTO(Order order) {
        OrderDTOs.OrderResponseDTO dto = new OrderDTOs.OrderResponseDTO();
        dto.setId(order.getId());
        dto.setStatus(order.getStatus().name());
        dto.setSubtotal(order.getSubtotal());
        dto.setDiscount(order.getDiscount());
        dto.setDeliveryCharge(order.getDeliveryCharge());
        dto.setTax(order.getTax());
        dto.setFinalAmount(order.getFinalAmount());
        dto.setCouponCode(order.getCouponCode());
        dto.setPaymentMethod(order.getPaymentMethod().name());
        dto.setPaymentStatus(order.getPaymentStatus().name());
        dto.setCreatedDate(order.getCreatedDate());

        // Map Address
        Address addr = order.getShippingAddress();
        AddressDTO addrDTO = new AddressDTO();
        addrDTO.setId(addr.getId());
        addrDTO.setHouseNumber(addr.getHouseNumber());
        addrDTO.setStreet(addr.getStreet());
        addrDTO.setLandmark(addr.getLandmark());
        addrDTO.setCity(addr.getCity());
        addrDTO.setState(addr.getState());
        addrDTO.setPincode(addr.getPincode());
        addrDTO.setIsDefault(addr.getIsDefault());
        dto.setShippingAddress(addrDTO);

        // Map Items
        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream().map(item -> {
                OrderDTOs.OrderItemResponseDTO itemDTO = new OrderDTOs.OrderItemResponseDTO();
                itemDTO.setId(item.getId());
                itemDTO.setProductId(item.getProduct().getId());
                itemDTO.setProductName(item.getProduct().getName());
                itemDTO.setQuantity(item.getQuantity());
                itemDTO.setPrice(item.getPrice());
                itemDTO.setUnit(item.getUnit());
                itemDTO.setWeight(item.getWeight());
                if (item.getProduct().getImages() != null && !item.getProduct().getImages().isEmpty()) {
                    itemDTO.setImageUrl(item.getProduct().getImages().get(0).getImageUrl());
                }
                return itemDTO;
            }).collect(Collectors.toList()));
        }

        return dto;
    }

    private void createSystemNotification(User user, String msg, Enums.NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(msg);
        notification.setReadStatus(false);
        notification.setType(type);
        notificationRepository.save(notification);
    }

    @Override
    public OrderDTOs.OrderResponseDTO placeOrder(Long userId, OrderDTOs.OrderRequestDTO requestDTO) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order. Shopping cart is empty.");
        }

        Address address = addressRepository.findById(requestDTO.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (!address.getUser().getId().equals(userId)) {
            throw new BadRequestException("Invalid delivery address selection.");
        }

        // Calculate Totals
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal itemDiscount = BigDecimal.ZERO;

        // Verify stock first
        for (CartItem item : cart.getItems()) {
            Product prod = item.getProduct();
            if (prod.getStockQuantity() < item.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product: " + prod.getName() + 
                        ". Available stock: " + prod.getStockQuantity());
            }
            BigDecimal originalItemTotal = prod.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(originalItemTotal);

            BigDecimal effectivePrice = prod.getDiscountPrice() != null ? prod.getDiscountPrice() : prod.getPrice();
            BigDecimal discountOnItem = prod.getPrice().subtract(effectivePrice).multiply(BigDecimal.valueOf(item.getQuantity()));
            itemDiscount = itemDiscount.add(discountOnItem);
        }

        BigDecimal netSubtotal = subtotal.subtract(itemDiscount);

        // Check Coupon
        BigDecimal couponDiscount = BigDecimal.ZERO;
        Coupon usedCoupon = null;
        if (requestDTO.getCouponCode() != null && !requestDTO.getCouponCode().trim().isEmpty()) {
            String code = requestDTO.getCouponCode().trim().toUpperCase();
            usedCoupon = couponRepository.findByCodeAndStatus(code, Enums.CouponStatus.ACTIVE).orElse(null);
            
            if (usedCoupon != null) {
                // Verify coupon eligibility
                if (usedCoupon.getExpiryDate().isAfter(LocalDate.now()) && 
                        netSubtotal.compareTo(usedCoupon.getMinOrderAmount()) >= 0 &&
                        usedCoupon.getTimesUsed() < usedCoupon.getUsageLimit()) {
                    
                    if (usedCoupon.getType() == Enums.CouponType.PERCENTAGE) {
                        couponDiscount = netSubtotal.multiply(usedCoupon.getValue()).divide(BigDecimal.valueOf(100.00), 2, RoundingMode.HALF_UP);
                    } else {
                        couponDiscount = usedCoupon.getValue();
                    }
                    // Prevent negative total
                    if (couponDiscount.compareTo(netSubtotal) > 0) {
                        couponDiscount = netSubtotal;
                    }
                }
            }
        }

        BigDecimal finalNetSubtotal = netSubtotal.subtract(couponDiscount);
        BigDecimal tax = finalNetSubtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal deliveryCharge = BigDecimal.ZERO;
        if (finalNetSubtotal.compareTo(BigDecimal.ZERO) > 0 && finalNetSubtotal.compareTo(BigDecimal.valueOf(500.00)) < 0) {
            deliveryCharge = BigDecimal.valueOf(40.00);
        }

        BigDecimal finalAmount = finalNetSubtotal.add(tax).add(deliveryCharge).setScale(2, RoundingMode.HALF_UP);

        // Create Order Entity
        Order order = new Order();
        order.setUser(cart.getUser());
        order.setShippingAddress(address);
        order.setSubtotal(subtotal);
        order.setDiscount(itemDiscount.add(couponDiscount));
        order.setDeliveryCharge(deliveryCharge);
        order.setTax(tax);
        order.setFinalAmount(finalAmount);
        order.setCouponCode(usedCoupon != null ? usedCoupon.getCode() : null);

        Enums.PaymentMethod method = Enums.PaymentMethod.COD;
        try {
            method = Enums.PaymentMethod.valueOf(requestDTO.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment method specified.");
        }
        order.setPaymentMethod(method);

        // Deduct Product Stock levels
        for (CartItem item : cart.getItems()) {
            Product prod = item.getProduct();
            prod.setStockQuantity(prod.getStockQuantity() - item.getQuantity());
            productRepository.save(prod);
        }

        // Mock payment gateway pipeline
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(finalAmount);
        payment.setPaymentMethod(method.name());

        if (method == Enums.PaymentMethod.COD) {
            order.setStatus(Enums.OrderStatus.PENDING);
            order.setPaymentStatus(Enums.PaymentStatus.PENDING);
            payment.setPaymentStatus("PENDING");
            payment.setTransactionId("COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else {
            // Mock Online Payment validations
            boolean paymentSuccess = false;
            String errorMsg = "Payment validation failed.";
            
            if (method == Enums.PaymentMethod.UPI) {
                if (requestDTO.getUpiId() != null && requestDTO.getUpiId().contains("@")) {
                    paymentSuccess = true;
                } else {
                    errorMsg = "Invalid UPI ID. Must contain '@'.";
                }
            } else if (method == Enums.PaymentMethod.CARD) {
                if (requestDTO.getCardNumber() != null && requestDTO.getCardNumber().trim().length() == 16 &&
                        requestDTO.getCvv() != null && requestDTO.getCvv().trim().length() == 3) {
                    paymentSuccess = true;
                } else {
                    errorMsg = "Invalid Card details. Must be a 16-digit card number and a 3-digit CVV.";
                }
            }

            if (paymentSuccess) {
                order.setStatus(Enums.OrderStatus.CONFIRMED);
                order.setPaymentStatus(Enums.PaymentStatus.SUCCESS);
                payment.setPaymentStatus("SUCCESS");
                payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                
                if (usedCoupon != null) {
                    usedCoupon.setTimesUsed(usedCoupon.getTimesUsed() + 1);
                    couponRepository.save(usedCoupon);
                }
            } else {
                // Rollback Stock deductions on payment failure
                for (CartItem item : cart.getItems()) {
                    Product prod = item.getProduct();
                    prod.setStockQuantity(prod.getStockQuantity() + item.getQuantity());
                    productRepository.save(prod);
                }
                throw new BadRequestException("Checkout aborted. " + errorMsg);
            }
        }

        // Save Order & Payment
        Order savedOrder = orderRepository.save(order);
        paymentRepository.save(payment);

        // Map and save Order Items
        for (CartItem item : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProduct(item.getProduct());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getProduct().getDiscountPrice() != null ? 
                    item.getProduct().getDiscountPrice() : item.getProduct().getPrice());
            orderItem.setUnit(item.getProduct().getUnit());
            orderItem.setWeight(item.getProduct().getWeight());
            orderItemRepository.save(orderItem);
        }

        // Clear cart
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();

        // Create System notification
        String statusText = method == Enums.PaymentMethod.COD ? "placed (COD)" : "confirmed";
        createSystemNotification(cart.getUser(), 
                "Your order #" + savedOrder.getId() + " has been successfully " + statusText + "!", 
                Enums.NotificationType.ORDER);

        return convertToResponseDTO(savedOrder);
    }

    @Override
    public OrderDTOs.OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return convertToResponseDTO(order);
    }

    @Override
    public Page<OrderDTOs.OrderResponseDTO> getOrdersByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByUserId(userId, pageable);
        return orderPage.map(this::convertToResponseDTO);
    }

    @Override
    public Page<OrderDTOs.OrderResponseDTO> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findAll(pageable);
        return orderPage.map(this::convertToResponseDTO);
    }

    @Override
    public OrderDTOs.OrderResponseDTO updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        Enums.OrderStatus newStatus;
        try {
            newStatus = Enums.OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status code: " + status);
        }

        // Business rules for cancellations / refunds
        if (newStatus == Enums.OrderStatus.CANCELLED && order.getStatus() != Enums.OrderStatus.CANCELLED) {
            // Restore product stock
            for (OrderItem item : order.getItems()) {
                Product prod = item.getProduct();
                prod.setStockQuantity(prod.getStockQuantity() + item.getQuantity());
                productRepository.save(prod);
            }
            order.setPaymentStatus(Enums.PaymentStatus.REFUNDED);
        }

        order.setStatus(newStatus);
        
        // Handle payment confirmations on deliveries/shipping
        if (newStatus == Enums.OrderStatus.DELIVERED && order.getPaymentStatus() == Enums.PaymentStatus.PENDING) {
            order.setPaymentStatus(Enums.PaymentStatus.SUCCESS);
            Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
            if (payment != null) {
                payment.setPaymentStatus("SUCCESS");
                paymentRepository.save(payment);
            }
        }

        Order updated = orderRepository.save(order);

        // Send alert
        createSystemNotification(order.getUser(), 
                "Order #" + order.getId() + " is now: " + newStatus.name().replace("_", " "), 
                Enums.NotificationType.ORDER);

        return convertToResponseDTO(updated);
    }

    @Override
    public OrderDTOs.OrderResponseDTO cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorised cancellation attempt.");
        }

        if (order.getStatus() != Enums.OrderStatus.PENDING && order.getStatus() != Enums.OrderStatus.CONFIRMED) {
            throw new BadRequestException("Orders cannot be cancelled once they have been packing or shipped.");
        }

        // Restore stock
        for (OrderItem item : order.getItems()) {
            Product prod = item.getProduct();
            prod.setStockQuantity(prod.getStockQuantity() + item.getQuantity());
            productRepository.save(prod);
        }

        order.setStatus(Enums.OrderStatus.CANCELLED);
        if (order.getPaymentStatus() == Enums.PaymentStatus.SUCCESS) {
            order.setPaymentStatus(Enums.PaymentStatus.REFUNDED);
            Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
            if (payment != null) {
                payment.setPaymentStatus("REFUNDED");
                paymentRepository.save(payment);
            }
        } else {
            order.setPaymentStatus(Enums.PaymentStatus.FAILED);
            Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
            if (payment != null) {
                payment.setPaymentStatus("FAILED");
                paymentRepository.save(payment);
            }
        }

        Order saved = orderRepository.save(order);
        createSystemNotification(order.getUser(), "You cancelled order #" + order.getId(), Enums.NotificationType.ORDER);
        return convertToResponseDTO(saved);
    }
}
