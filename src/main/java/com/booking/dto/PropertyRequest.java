package com.booking.dto;

import com.booking.entity.Property;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PropertyRequest {
    
    @NotBlank(message = "Property name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Property type is required")
    private Property.PropertyType propertyType;
    
    @NotBlank(message = "Address is required")
    private String addressLine1;
    
    private String addressLine2;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "State is required")
    private String state;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    @NotBlank(message = "Postal code is required")
    private String postalCode;
    
    private Double latitude;
    
    private Double longitude;
    
    @NotNull(message = "Price per night is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerNight;
    
    @NotNull(message = "Maximum guests is required")
    @Min(value = 1, message = "At least 1 guest must be allowed")
    private Integer maxGuests;
    
    @NotNull(message = "Number of bedrooms is required")
    @Min(value = 0, message = "Bedrooms cannot be negative")
    private Integer bedrooms;
    
    @NotNull(message = "Number of bathrooms is required")
    @Min(value = 1, message = "At least 1 bathroom is required")
    private Integer bathrooms;
    
    private List<String> amenities;
    
    private List<String> photoUrls;
}
