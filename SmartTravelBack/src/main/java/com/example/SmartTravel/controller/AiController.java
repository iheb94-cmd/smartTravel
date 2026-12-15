
package com.example.SmartTravel.controller;

import com.example.SmartTravel.dto.AiChatRequest;
import com.example.SmartTravel.dto.AiChatResponse;
import com.example.SmartTravel.service.AiService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public AiChatResponse chat(
            @RequestBody AiChatRequest request) {

        return aiService.chat(request.message());
    }
}
