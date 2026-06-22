package com.generalstore.service;

import com.generalstore.dto.ProductDTO;
import java.util.List;

public interface WishlistService {
    List<ProductDTO> getWishlistByUserId(Long userId);
    void addProductToWishlist(Long userId, Long productId);
    void removeProductFromWishlist(Long userId, Long productId);
    boolean isProductInWishlist(Long userId, Long productId);
}
