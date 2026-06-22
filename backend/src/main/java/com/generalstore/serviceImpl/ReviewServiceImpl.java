package com.generalstore.serviceImpl;

import com.generalstore.dto.ReviewDTO;
import com.generalstore.entity.Product;
import com.generalstore.entity.Review;
import com.generalstore.entity.User;
import com.generalstore.exception.BadRequestException;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.ProductRepository;
import com.generalstore.repository.ReviewRepository;
import com.generalstore.repository.UserRepository;
import com.generalstore.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    private ReviewDTO convertToDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setProductId(review.getProduct().getId());
        dto.setProductName(review.getProduct().getName());
        dto.setUserId(review.getUser().getId());
        dto.setUserName(review.getUser().getName());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedDate(review.getCreatedDate());
        return dto;
    }

    private void updateProductRatingStats(Product product) {
        Double avgRating = reviewRepository.calculateAverageRatingByProductId(product.getId());
        int reviewCount = reviewRepository.countByProductId(product.getId());

        product.setRating(BigDecimal.valueOf(avgRating));
        product.setReviewCount(reviewCount);
        productRepository.save(product);
    }

    @Override
    public List<ReviewDTO> getReviewsByProductId(Long productId) {
        return reviewRepository.findByProductId(productId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ReviewDTO addReview(Long userId, ReviewDTO reviewDTO) {
        Product product = productRepository.findById(reviewDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (reviewRepository.findByUserIdAndProductId(userId, product.getId()).isPresent()) {
            throw new BadRequestException("You have already reviewed this product");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());

        Review saved = reviewRepository.save(review);
        updateProductRatingStats(product);

        return convertToDTO(saved);
    }

    @Override
    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorised review deletion attempt.");
        }

        Product product = review.getProduct();
        reviewRepository.delete(review);
        updateProductRatingStats(product);
    }
}
