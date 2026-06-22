package com.generalstore.serviceImpl;

import com.generalstore.dto.AddressDTO;
import com.generalstore.dto.DashboardDTO;
import com.generalstore.dto.OrderDTOs;
import com.generalstore.dto.ProductDTO;
import com.generalstore.entity.Address;
import com.generalstore.entity.Enums;
import com.generalstore.entity.Order;
import com.generalstore.entity.Product;
import com.generalstore.entity.ProductImage;
import com.generalstore.repository.OrderRepository;
import com.generalstore.repository.ProductRepository;
import com.generalstore.repository.UserRepository;
import com.generalstore.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private ProductDTO convertToProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        dto.setSubcategoryId(product.getSubCategory().getId());
        dto.setSubcategoryName(product.getSubCategory().getName());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setBrand(product.getBrand());
        dto.setPrice(product.getPrice());
        dto.setDiscountPrice(product.getDiscountPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setUnit(product.getUnit());
        dto.setWeight(product.getWeight());
        dto.setRating(product.getRating());
        dto.setReviewCount(product.getReviewCount());
        dto.setStatus(product.getStatus().name());
        if (product.getImages() != null) {
            dto.setImageUrls(product.getImages().stream()
                    .map(ProductImage::getImageUrl)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    private OrderDTOs.OrderResponseDTO convertToOrderResponseDTO(Order order) {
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
                return itemDTO;
            }).collect(Collectors.toList()));
        }

        return dto;
    }

    @Override
    public DashboardDTO getDashboardSummary() {
        DashboardDTO dto = new DashboardDTO();

        // Customer Count (role = CUSTOMER)
        long customerCount = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Enums.UserRole.CUSTOMER)
                .count();
        dto.setTotalCustomers(customerCount);

        // Product Count
        dto.setTotalProducts(productRepository.countTotalProducts());

        // Order Count
        dto.setTotalOrders(orderRepository.countTotalOrders());

        // Revenue Count
        dto.setTotalRevenue(orderRepository.calculateTotalRevenue());

        // Low stock products (stock < 5)
        List<ProductDTO> lowStock = productRepository.findByStockQuantityLessThanAndStatus(5, Enums.ProductStatus.ACTIVE)
                .stream()
                .map(this::convertToProductDTO)
                .collect(Collectors.toList());
        dto.setLowStockProducts(lowStock);

        // Recent orders (last 5 orders)
        Pageable pageable = PageRequest.of(0, 5, Sort.by("createdDate").descending());
        List<OrderDTOs.OrderResponseDTO> recentOrders = orderRepository.findAll(pageable)
                .getContent()
                .stream()
                .map(this::convertToOrderResponseDTO)
                .collect(Collectors.toList());
        dto.setRecentOrders(recentOrders);

        // Monthly Sales (last 6 months)
        Map<String, BigDecimal> monthlySales = new LinkedHashMap<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime temp = now.minusMonths(i);
            LocalDateTime startOfMonth = temp.with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime endOfMonth = temp.with(TemporalAdjusters.lastDayOfMonth()).withHour(23).withMinute(59).withSecond(59).withNano(999999999);
            
            BigDecimal revenue = orderRepository.calculateRevenueBetween(startOfMonth, endOfMonth);
            String monthName = temp.getMonth().name().substring(0, 3) + " " + temp.getYear();
            monthlySales.put(monthName, revenue);
        }
        dto.setMonthlySales(monthlySales);

        return dto;
    }
}
