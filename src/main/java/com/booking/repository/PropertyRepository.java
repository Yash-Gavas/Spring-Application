package com.booking.repository;

import com.booking.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByOwnerId(Long ownerId);
    
    @Query("SELECT p FROM Property p WHERE " +
           "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:country IS NULL OR LOWER(p.country) LIKE LOWER(CONCAT('%', :country, '%'))) AND " +
           "(:minPrice IS NULL OR p.pricePerNight >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.pricePerNight <= :maxPrice) AND " +
           "(:minGuests IS NULL OR p.maxGuests >= :minGuests) AND " +
           "(:minRating IS NULL OR p.averageRating >= :minRating) AND " +
           "p.available = true")
    List<Property> searchProperties(
        @Param("city") String city,
        @Param("country") String country,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("minGuests") Integer minGuests,
        @Param("minRating") Double minRating
    );
    
    List<Property> findByAvailableTrue();
    
    List<Property> findByCity(String city);
    
    @Query("SELECT p FROM Property p WHERE p.sustainabilityScore >= :minScore AND p.available = true")
    List<Property> findBySustainabilityScoreGreaterThanEqual(@Param("minScore") Double minScore);
}
