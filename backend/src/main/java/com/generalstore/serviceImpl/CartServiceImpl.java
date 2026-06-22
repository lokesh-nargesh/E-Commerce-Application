package com.generalstore.serviceImpl;

import com.generalstore.dto.CartDTO;
import com.generalstore.dto.CartItemDTO;
import com.generalstore.entity.Cart;
import com.generalstore.entity.CartItem;
import com.generalstore.entity.Product;
import com.generalstore.entity.User;
import com.generalstore.exception.BadRequestException;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.CartItemRepository;
import com.generalstore.repository.CartRepository;
import com.generalstore.repository.ProductRepository;
import com.generalstore.repository.UserRepository;
import com.generalstore.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    private CartDTO convertToCartDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setCartId(cart.getId());

        List<CartItemDTO> itemDTOs = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            Product prod = item.getProduct();
            CartItemDTO itemDTO = new CartItemDTO();
            itemDTO.setCartItemId(item.getId());
            itemDTO.setProductId(prod.getId());
            itemDTO.setProductName(prod.getName());
            itemDTO.setBrand(prod.getBrand());
            itemDTO.setPrice(prod.getPrice());
            itemDTO.setDiscountPrice(prod.getDiscountPrice());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setUnit(prod.getUnit());
            itemDTO.setWeight(prod.getWeight());
            itemDTO.setStockQuantity(prod.getStockQuantity());
            
            if (prod.getImages() != null && !prod.getImages().isEmpty()) {
                itemDTO.setImageUrl(prod.getImages().get(0).getImageUrl());
            }

            // Calculate subtotals
            BigDecimal originalItemTotal = prod.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(originalItemTotal);

            BigDecimal effectivePrice = prod.getDiscountPrice() != null ? prod.getDiscountPrice() : prod.getPrice();
            BigDecimal discountOnItem = prod.getPrice().subtract(effectivePrice).multiply(BigDecimal.valueOf(item.getQuantity()));
            totalDiscount = totalDiscount.add(discountOnItem);

            itemDTOs.add(itemDTO);
        }

        dto.setItems(itemDTOs);
        dto.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        dto.setDiscount(totalDiscount.setScale(2, RoundingMode.HALF_UP));

        // Tax: 5% of discounted subtotal
        BigDecimal discountedSubtotal = subtotal.subtract(totalDiscount);
        BigDecimal tax = discountedSubtotal.multiply(BigDecimal.valueOf(0.05)).setScale(2, RoundingMode.HALF_UP);
        dto.setTax(tax);

        // Delivery Charge: 40 if discounted subtotal < 500, otherwise 0
        BigDecimal deliveryCharge = BigDecimal.ZERO;
        if (discountedSubtotal.compareTo(BigDecimal.ZERO) > 0 && discountedSubtotal.compareTo(BigDecimal.valueOf(500)) < 0) {
            deliveryCharge = BigDecimal.valueOf(40.00);
        }
        dto.setDeliveryCharge(deliveryCharge);

        // Final Amount = (Subtotal - Discount) + Tax + Delivery Charge
        BigDecimal finalAmount = discountedSubtotal.add(tax).add(deliveryCharge).setScale(2, RoundingMode.HALF_UP);
        dto.setFinalAmount(finalAmount);

        return dto;
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    @Override
    public CartDTO getCartByUserId(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return convertToCartDTO(cart);
    }

    @Override
    public CartDTO addItemToCart(Long userId, Long productId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
            cart.getItems().add(item);
        } else {
            int newQuantity = item.getQuantity() + quantity;
            if (product.getStockQuantity() < newQuantity) {
                throw new BadRequestException("Cannot add more. Insufficient stock.");
            }
            item.setQuantity(newQuantity);
        }

        cartItemRepository.save(item);
        return convertToCartDTO(cart);
    }

    @Override
    public CartDTO updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Unauthorised cart modification attempt.");
        }

        Product product = item.getProduct();
        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock. Only " + product.getStockQuantity() + " available.");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return convertToCartDTO(cart);
    }

    @Override
    public CartDTO removeCartItem(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Unauthorised cart modification attempt.");
        }

        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return convertToCartDTO(cart);
    }

    @Override
    public CartDTO clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();
        return convertToCartDTO(cart);
    }
}
