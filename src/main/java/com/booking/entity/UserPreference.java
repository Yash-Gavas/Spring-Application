package com.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @ElementCollection
    @CollectionTable(name = "preferred_destinations", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "destination")
    private List<String> preferredDestinations = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "preferred_property_types", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "property_type")
    private List<String> preferredPropertyTypes = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "preferred_amenities", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "amenity")
    private List<String> preferredAmenities = new ArrayList<>();
    
    private Double minPriceRange;
    
    private Double maxPriceRange;
    
    private Boolean prefersSustainableProperties = false;
    
    private String travelStyle;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
