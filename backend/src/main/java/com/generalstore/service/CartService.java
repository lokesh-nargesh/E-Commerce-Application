package com.generalstore.service;

import com.generalstore.dto.CartDTO;

public interface CartService {
    CartDTO getCartByUserId(Long userId);
    CartDTO addItemToCart(Long userId, Long productId, Integer quantity);
    CartDTO updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity);
    CartDTO removeCartItem(Long userId, Long cartItemId);
    CartDTO clearCart(Long userId);
}
