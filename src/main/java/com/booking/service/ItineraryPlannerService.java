package com.booking.service;

import com.booking.entity.Property;
import com.booking.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItineraryPlannerService {
    
    private final PropertyRepository propertyRepository;
    
    @Value("${gemini.api.key:}")
    private String geminiApiKey;
    
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent";
    
    public String generateItinerary(String prompt, String destination, Integer days, String budget) {
        try {
            if (geminiApiKey == null || geminiApiKey.isEmpty()) {
                return generateMockItinerary(destination, days, budget);
            }
            
            List<Property> properties = propertyRepository.findByCity(destination);
            
            StringBuilder propertyInfo = new StringBuilder("\n\nAvailable properties in " + destination + ":\n");
            for (Property property : properties.subList(0, Math.min(5, properties.size()))) {
                propertyInfo.append("- ").append(property.getName())
                    .append(" (").append(property.getPropertyType()).append("): $")
                    .append(property.getPricePerNight()).append("/night\n");
            }
            
            String fullPrompt = String.format(
                "Create a detailed %d-day %s trip itinerary for %s. " +
                "Include daily activities, recommended restaurants, sightseeing spots, " +
                "and estimated costs. Format the response in a clear, structured way with days and activities." +
                "%s",
                days, budget, destination, propertyInfo.toString()
            );
            
            String requestBody = String.format(
                "{\"contents\":[{\"parts\":[{\"text\":\"%s\"}]}]}",
                fullPrompt.replace("\"", "\\\"").replace("\n", "\\n")
            );
            
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GEMINI_API_URL + "?key=" + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
            
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                String responseBody = response.body();
                return extractTextFromGeminiResponse(responseBody);
            } else {
                log.error("Gemini API error: {}", response.body());
                return generateMockItinerary(destination, days, budget);
            }
            
        } catch (Exception e) {
            log.error("Error generating itinerary with Gemini: {}", e.getMessage());
            return generateMockItinerary(destination, days, budget);
        }
    }
    
    private String extractTextFromGeminiResponse(String responseBody) {
        try {
            int textStart = responseBody.indexOf("\"text\": \"") + 9;
            int textEnd = responseBody.indexOf("\"", textStart);
            String text = responseBody.substring(textStart, textEnd);
            return text.replace("\\n", "\n").replace("\\\"", "\"");
        } catch (Exception e) {
            return responseBody;
        }
    }
    
    private String generateMockItinerary(String destination, Integer days, String budget) {
        List<Property> properties = propertyRepository.findByCity(destination);
        
        StringBuilder itinerary = new StringBuilder();
        itinerary.append("# ").append(days).append("-Day ").append(budget).append(" Trip to ").append(destination).append("\n\n");
        
        itinerary.append("## Accommodation Recommendations\n");
        for (int i = 0; i < Math.min(3, properties.size()); i++) {
            Property prop = properties.get(i);
            itinerary.append("### ").append(prop.getName()).append("\n");
            itinerary.append("- Type: ").append(prop.getPropertyType()).append("\n");
            itinerary.append("- Price: $").append(prop.getPricePerNight()).append("/night\n");
            itinerary.append("- Location: ").append(prop.getAddressLine1()).append(", ").append(prop.getCity()).append("\n\n");
        }
        
        for (int day = 1; day <= days; day++) {
            itinerary.append("## Day ").append(day).append("\n");
            itinerary.append("### Morning\n");
            itinerary.append("- Visit local landmarks and attractions\n");
            itinerary.append("- Explore the city center\n\n");
            
            itinerary.append("### Afternoon\n");
            itinerary.append("- Lunch at local restaurant (Budget: $").append(budget.equals("budget-friendly") ? "15-25" : "30-50").append(")\n");
            itinerary.append("- Visit museums or cultural sites\n\n");
            
            itinerary.append("### Evening\n");
            itinerary.append("- Dinner at recommended restaurant\n");
            itinerary.append("- Optional: Evening entertainment or nightlife\n\n");
        }
        
        itinerary.append("## Estimated Total Cost\n");
        int accommodationCost = days * (budget.equals("budget-friendly") ? 80 : 150);
        int foodCost = days * (budget.equals("budget-friendly") ? 40 : 80);
        int activitiesCost = days * (budget.equals("budget-friendly") ? 30 : 60);
        
        itinerary.append("- Accommodation: $").append(accommodationCost).append("\n");
        itinerary.append("- Food: $").append(foodCost).append("\n");
        itinerary.append("- Activities: $").append(activitiesCost).append("\n");
        itinerary.append("- **Total**: $").append(accommodationCost + foodCost + activitiesCost).append("\n");
        
        return itinerary.toString();
    }
}
