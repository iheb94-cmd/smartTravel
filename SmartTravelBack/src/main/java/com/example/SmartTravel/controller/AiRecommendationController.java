
package com.example.SmartTravel.controller;

import com.example.SmartTravel.dto.AiRecommendationRequest;
import com.example.SmartTravel.dto.AiRecommendationResponse;
import com.example.SmartTravel.service.AiRecommendationService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiRecommendationController {

    private final AiRecommendationService recommendationService;

    public AiRecommendationController(
            AiRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/recommendations")
    public List<AiRecommendationResponse> getRecommendations(
            @Valid @RequestBody AiRecommendationRequest request) {

        return recommendationService.recommander(request);
    }
}
