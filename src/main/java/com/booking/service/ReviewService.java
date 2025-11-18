package com.booking.service;

import com.booking.dto.ReviewRequest;
import com.booking.dto.ReviewResponse;
import com.booking.entity.Property;
import com.booking.entity.Review;
import com.booking.entity.User;
import com.booking.repository.PropertyRepository;
import com.booking.repository.ReviewRepository;
import com.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public ReviewResponse createReview(ReviewRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        if (reviewRepository.existsByUserIdAndPropertyId(user.getId(), property.getId())) {
            throw new RuntimeException("You have already reviewed this property");
        }
        
        Review review = Review.builder()
                .property(property)
                .user(user)
                .rating(request.getRating())
                .comment(request.getComment())
                .cleanlinessRating(request.getCleanlinessRating())
                .locationRating(request.getLocationRating())
                .valueRating(request.getValueRating())
                .build();
        
        review = reviewRepository.save(review);
        
        updatePropertyRating(property.getId());
        
        return mapToResponse(review);
    }
    
    @Transactional
    public ReviewResponse updateReview(Long reviewId, ReviewRequest request, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        
        if (!review.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to update this review");
        }
        
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCleanlinessRating(request.getCleanlinessRating());
        review.setLocationRating(request.getLocationRating());
        review.setValueRating(request.getValueRating());
        
        review = reviewRepository.save(review);
        
        updatePropertyRating(review.getProperty().getId());
        
        return mapToResponse(review);
    }
    
    public List<ReviewResponse> getPropertyReviews(Long propertyId) {
        return reviewRepository.findByPropertyId(propertyId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<ReviewResponse> getUserReviews(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return reviewRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteReview(Long reviewId, String userEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        
        if (!review.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to delete this review");
        }
        
        Long propertyId = review.getProperty().getId();
        reviewRepository.delete(review);
        
        updatePropertyRating(propertyId);
    }
    
    private void updatePropertyRating(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        Double averageRating = reviewRepository.calculateAverageRating(propertyId);
        Integer totalReviews = reviewRepository.countByPropertyId(propertyId);
        
        property.setAverageRating(averageRating != null ? averageRating : 0.0);
        property.setTotalReviews(totalReviews);
        
        propertyRepository.save(property);
    }
    
    private ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .propertyId(review.getProperty().getId())
                .propertyName(review.getProperty().getName())
                .userId(review.getUser().getId())
                .userName(review.getUser().getFirstName() + " " + review.getUser().getLastName())
                .rating(review.getRating())
                .comment(review.getComment())
                .cleanlinessRating(review.getCleanlinessRating())
                .locationRating(review.getLocationRating())
                .valueRating(review.getValueRating())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
