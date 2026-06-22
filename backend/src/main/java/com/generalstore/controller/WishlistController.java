package com.generalstore.controller;

import com.generalstore.dto.MessageResponse;
import com.generalstore.dto.ProductDTO;
import com.generalstore.security.UserDetailsImpl;
import com.generalstore.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/wishlist")
@PreAuthorize("hasRole('CUSTOMER')")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getId();
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getWishlist() {
        return ResponseEntity.ok(wishlistService.getWishlistByUserId(getCurrentUserId()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<MessageResponse> addToWishlist(@PathVariable Long productId) {
        wishlistService.addProductToWishlist(getCurrentUserId(), productId);
        return ResponseEntity.ok(new MessageResponse("Product added to wishlist"));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<MessageResponse> removeFromWishlist(@PathVariable Long productId) {
        wishlistService.removeProductFromWishlist(getCurrentUserId(), productId);
        return ResponseEntity.ok(new MessageResponse("Product removed from wishlist"));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<Boolean> isProductInWishlist(@PathVariable Long productId) {
        return ResponseEntity.ok(wishlistService.isProductInWishlist(getCurrentUserId(), productId));
    }
}
