package com.booking.service;

import com.booking.dto.PropertyRequest;
import com.booking.dto.PropertyResponse;
import com.booking.entity.Property;
import com.booking.entity.User;
import com.booking.repository.PropertyRepository;
import com.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PropertyService {
    
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public PropertyResponse createProperty(PropertyRequest request, String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Property property = Property.builder()
                .owner(owner)
                .name(request.getName())
                .description(request.getDescription())
                .propertyType(request.getPropertyType())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .pricePerNight(request.getPricePerNight())
                .maxGuests(request.getMaxGuests())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .amenities(request.getAmenities())
                .photoUrls(request.getPhotoUrls())
                .available(true)
                .build();
        
        property = propertyRepository.save(property);
        return mapToResponse(property);
    }
    
    @Transactional
    public PropertyResponse updateProperty(Long propertyId, PropertyRequest request, String userEmail) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        if (!property.getOwner().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to update this property");
        }
        
        property.setName(request.getName());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setAddressLine1(request.getAddressLine1());
        property.setAddressLine2(request.getAddressLine2());
        property.setCity(request.getCity());
        property.setState(request.getState());
        property.setCountry(request.getCountry());
        property.setPostalCode(request.getPostalCode());
        property.setLatitude(request.getLatitude());
        property.setLongitude(request.getLongitude());
        property.setPricePerNight(request.getPricePerNight());
        property.setMaxGuests(request.getMaxGuests());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setAmenities(request.getAmenities());
        property.setPhotoUrls(request.getPhotoUrls());
        
        property = propertyRepository.save(property);
        return mapToResponse(property);
    }
    
    public PropertyResponse getPropertyById(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        return mapToResponse(property);
    }
    
    public List<PropertyResponse> getAllProperties() {
        return propertyRepository.findByAvailableTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<PropertyResponse> getMyProperties(String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return propertyRepository.findByOwnerId(owner.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<PropertyResponse> searchProperties(
            String city,
            String country,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minGuests,
            Double minRating
    ) {
        return propertyRepository.searchProperties(city, country, minPrice, maxPrice, minGuests, minRating)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteProperty(Long propertyId, String userEmail) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        
        if (!property.getOwner().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to delete this property");
        }
        
        propertyRepository.delete(property);
    }
    
    private PropertyResponse mapToResponse(Property property) {
        return PropertyResponse.builder()
                .id(property.getId())
                .ownerId(property.getOwner().getId())
                .ownerName(property.getOwner().getFirstName() + " " + property.getOwner().getLastName())
                .name(property.getName())
                .description(property.getDescription())
                .propertyType(property.getPropertyType())
                .addressLine1(property.getAddressLine1())
                .addressLine2(property.getAddressLine2())
                .city(property.getCity())
                .state(property.getState())
                .country(property.getCountry())
                .postalCode(property.getPostalCode())
                .latitude(property.getLatitude())
                .longitude(property.getLongitude())
                .pricePerNight(property.getPricePerNight())
                .maxGuests(property.getMaxGuests())
                .bedrooms(property.getBedrooms())
                .bathrooms(property.getBathrooms())
                .amenities(property.getAmenities())
                .photoUrls(property.getPhotoUrls())
                .available(property.getAvailable())
                .averageRating(property.getAverageRating())
                .totalReviews(property.getTotalReviews())
                .createdAt(property.getCreatedAt())
                .updatedAt(property.getUpdatedAt())
                .build();
    }
}
