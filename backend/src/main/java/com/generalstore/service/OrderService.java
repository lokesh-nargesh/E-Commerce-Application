package com.generalstore.service;

import com.generalstore.dto.OrderDTOs;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderDTOs.OrderResponseDTO placeOrder(Long userId, OrderDTOs.OrderRequestDTO requestDTO);
    OrderDTOs.OrderResponseDTO getOrderById(Long id);
    Page<OrderDTOs.OrderResponseDTO> getOrdersByUserId(Long userId, int page, int size);
    Page<OrderDTOs.OrderResponseDTO> getAllOrders(int page, int size);
    OrderDTOs.OrderResponseDTO updateOrderStatus(Long orderId, String status);
    OrderDTOs.OrderResponseDTO cancelOrder(Long userId, Long orderId);
}
