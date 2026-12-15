
package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.AiChatResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final RestClient restClient = RestClient.create();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.model}")
    private String model;

    public AiChatResponse chat(String message) {

        // Vérifier le message
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Le message ne doit pas être vide."
            );
        }

        // Préparer la requête envoyée à Groq
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content",
                                "Tu es SmartTravel Assistant, un assistant " +
                                        "intelligent spécialisé dans le tourisme et les voyages. " +
                                        "Réponds en français de manière claire, simple et utile. " +
                                        "Aide les utilisateurs à découvrir des destinations, " +
                                        "organiser leurs voyages et préparer leurs itinéraires. " +
                                        "Ne fabrique jamais de prix ou de disponibilités."
                        ),
                        Map.of(
                                "role", "user",
                                "content", message
                        )
                )
        );

        // Envoyer la requête à Groq
        String rawResponse = restClient.post()
                .uri(apiUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(String.class);

        try {

            // Convertir la réponse en JSON
            JsonNode response = objectMapper.readTree(rawResponse);

            // Récupérer la réponse de l'IA
            String answer = response
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

            if (answer.isBlank()) {
                throw new RuntimeException(
                        "Aucune réponse reçue du service IA."
                );
            }

            return new AiChatResponse(answer);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erreur lors du traitement de la réponse IA : "
                            + e.getMessage(), e
            );
        }
    }
}
