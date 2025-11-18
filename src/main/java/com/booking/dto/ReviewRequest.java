package com.booking.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewRequest {
    
    @NotNull(message = "Property ID is required")
    private Long propertyId;
    
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;
    
    private String comment;
    
    @Min(value = 1)
    @Max(value = 5)
    private Integer cleanlinessRating;
    
    @Min(value = 1)
    @Max(value = 5)
    private Integer locationRating;
    
    @Min(value = 1)
    @Max(value = 5)
    private Integer valueRating;
}
