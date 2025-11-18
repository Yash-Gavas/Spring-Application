package com.booking.controller;

import com.booking.dto.ItineraryRequest;
import com.booking.dto.ItineraryResponse;
import com.booking.entity.Property;
import com.booking.security.JwtUtil;
import com.booking.service.ItineraryPlannerService;
import com.booking.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Features", description = "AI-powered features including itinerary planner and recommendations")
public class AIController {
    
    private final ItineraryPlannerService itineraryPlannerService;
    private final RecommendationService recommendationService;
    private final JwtUtil jwtUtil;
    
    @PostMapping("/itinerary")
    @Operation(summary = "Generate AI-powered trip itinerary")
    public ResponseEntity<ItineraryResponse> generateItinerary(
            @RequestBody ItineraryRequest request
    ) {
        String itinerary = itineraryPlannerService.generateItinerary(
            request.getPrompt(),
            request.getDestination(),
            request.getDays(),
            request.getBudget()
        );
        
        ItineraryResponse response = ItineraryResponse.builder()
            .itinerary(itinerary)
            .destination(request.getDestination())
            .days(request.getDays())
            .budget(request.getBudget())
            .build();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/recommendations")
    @Operation(summary = "Get personalized property recommendations")
    public ResponseEntity<List<Property>> getRecommendations(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "10") int limit
    ) {
        String jwt = token.replace("Bearer ", "");
        String email = jwtUtil.extractUsername(jwt);
        Long userId = jwtUtil.extractUserId(jwt);
        
        List<Property> recommendations = recommendationService.getPersonalizedRecommendations(userId, limit);
        return ResponseEntity.ok(recommendations);
    }
    
    @GetMapping("/recommended-destinations")
    @Operation(summary = "Get recommended destinations based on user behavior")
    public ResponseEntity<List<String>> getRecommendedDestinations(
            @RequestHeader("Authorization") String token
    ) {
        String jwt = token.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(jwt);
        
        List<String> destinations = recommendationService.getRecommendedDestinations(userId);
        return ResponseEntity.ok(destinations);
    }
}
