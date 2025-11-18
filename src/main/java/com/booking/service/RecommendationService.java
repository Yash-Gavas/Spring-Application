package com.booking.service;

import com.booking.entity.*;
import com.booking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {
    
    private final PropertyRepository propertyRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final BookingRepository bookingRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    
    public List<Property> getPersonalizedRecommendations(Long userId, int limit) {
        List<SearchHistory> searchHistory = searchHistoryRepository.findByUserIdOrderBySearchedAtDesc(userId);
        List<Booking> pastBookings = bookingRepository.findByUserId(userId);
        Optional<UserPreference> userPrefOpt = userPreferenceRepository.findByUserId(userId);
        
        Map<String, Integer> destinationScores = new HashMap<>();
        Map<String, Integer> propertyTypeScores = new HashMap<>();
        Set<String> preferredAmenities = new HashSet<>();
        
        for (SearchHistory search : searchHistory) {
            if (search.getDestination() != null) {
                destinationScores.merge(search.getDestination(), 2, Integer::sum);
            }
            if (search.getPropertyType() != null) {
                propertyTypeScores.merge(search.getPropertyType(), 1, Integer::sum);
            }
        }
        
        for (Booking booking : pastBookings) {
            String city = booking.getProperty().getCity();
            destinationScores.merge(city, 5, Integer::sum);
            propertyTypeScores.merge(booking.getProperty().getPropertyType().name(), 3, Integer::sum);
            preferredAmenities.addAll(booking.getProperty().getAmenities());
        }
        
        if (userPrefOpt.isPresent()) {
            UserPreference pref = userPrefOpt.get();
            pref.getPreferredDestinations().forEach(dest -> destinationScores.merge(dest, 3, Integer::sum));
            pref.getPreferredPropertyTypes().forEach(type -> propertyTypeScores.merge(type, 2, Integer::sum));
            preferredAmenities.addAll(pref.getPreferredAmenities());
        }
        
        List<Property> allProperties = propertyRepository.findAll();
        
        List<Property> scoredProperties = allProperties.stream()
            .map(property -> {
                int score = 0;
                
                score += destinationScores.getOrDefault(property.getCity(), 0) * 10;
                score += propertyTypeScores.getOrDefault(property.getPropertyType().name(), 0) * 5;
                
                long matchingAmenities = property.getAmenities().stream()
                    .filter(preferredAmenities::contains)
                    .count();
                score += matchingAmenities * 3;
                
                if (property.getAverageRating() != null) {
                    score += (int)(property.getAverageRating() * 2);
                }
                
                if (userPrefOpt.isPresent() && userPrefOpt.get().getPrefersSustainableProperties() 
                    && property.getSustainabilityScore() > 0.7) {
                    score += 15;
                }
                
                return new PropertyScore(property, score);
            })
            .sorted(Comparator.comparingInt(PropertyScore::getScore).reversed())
            .limit(limit)
            .map(PropertyScore::getProperty)
            .collect(Collectors.toList());
        
        return scoredProperties;
    }
    
    public List<String> getRecommendedDestinations(Long userId) {
        List<String> topSearchedDestinations = searchHistoryRepository.findTopDestinationsByUserId(userId);
        List<Booking> pastBookings = bookingRepository.findByUserId(userId);
        
        Set<String> destinations = new LinkedHashSet<>();
        destinations.addAll(topSearchedDestinations.subList(0, Math.min(5, topSearchedDestinations.size())));
        
        pastBookings.stream()
            .map(booking -> booking.getProperty().getCity())
            .distinct()
            .limit(5)
            .forEach(destinations::add);
        
        if (destinations.isEmpty()) {
            return Arrays.asList("Paris", "London", "New York", "Tokyo", "Rome");
        }
        
        return new ArrayList<>(destinations);
    }
    
    private static class PropertyScore {
        private final Property property;
        private final int score;
        
        public PropertyScore(Property property, int score) {
            this.property = property;
            this.score = score;
        }
        
        public Property getProperty() {
            return property;
        }
        
        public int getScore() {
            return score;
        }
    }
}
