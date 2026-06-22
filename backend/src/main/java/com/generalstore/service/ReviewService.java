package com.generalstore.service;

import com.generalstore.dto.ReviewDTO;
import java.util.List;

public interface ReviewService {
    List<ReviewDTO> getReviewsByProductId(Long productId);
    ReviewDTO addReview(Long userId, ReviewDTO reviewDTO);
    void deleteReview(Long userId, Long reviewId);
}
