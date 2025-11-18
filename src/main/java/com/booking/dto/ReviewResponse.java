package com.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long propertyId;
    private String propertyName;
    private Long userId;
    private String userName;
    private Integer rating;
    private String comment;
    private Integer cleanlinessRating;
    private Integer locationRating;
    private Integer valueRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
