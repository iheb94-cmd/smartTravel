
package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.AiRecommendationRequest;
import com.example.SmartTravel.dto.AiRecommendationResponse;
import com.example.SmartTravel.entity.Offre;
import com.example.SmartTravel.repository.OffreRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AiRecommendationService {

    private final OffreRepository offreRepository;
    private final RestClient restClient = RestClient.create();
    private final ObjectMapper objectMapper =
            new ObjectMapper().findAndRegisterModules();

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.api.model}")
    private String model;

    public AiRecommendationService(OffreRepository offreRepository) {
        this.offreRepository = offreRepository;
    }

    public List<AiRecommendationResponse> recommander(
            AiRecommendationRequest request) {

        // 1. Récupérer les offres disponibles
        List<Offre> offres = offreRepository
                .findByStatutAndNombrePlacesGreaterThan(
                        com.example.SmartTravel.enums.StatutOffre.DISPONIBLE,
                        0
                );

        // 2. Appliquer les critères obligatoires
        offres = offres.stream()
                .filter(o -> request.getBudgetMax() == null
                        || o.getPrixTotal().compareTo(
                        request.getBudgetMax()) <= 0)
                .filter(o -> request.getNombreVoyageurs() == null
                        || o.getNombrePlaces() >=
                        request.getNombreVoyageurs())
                .toList();

        if (offres.isEmpty()) {
            return List.of();
        }

        // 3. Préparer les informations réelles pour Groq
        List<Map<String, Object>> candidats = new ArrayList<>();

        for (Offre o : offres) {
            Map<String, Object> candidat = new LinkedHashMap<>();

            candidat.put("idOffre", o.getIdOffre());
            candidat.put("nomOffre", o.getNomOffre());
            candidat.put("prixTotal", o.getPrixTotal());
            candidat.put("dateDebut", o.getDateDebut());
            candidat.put("dateFin", o.getDateFin());
            candidat.put("nombrePlaces", o.getNombrePlaces());

            candidat.put("vol", Map.of(
                    "numero", o.getVol().getNumeroVol(),
                    "depart", o.getVol().getVilleDepart(),
                    "arrivee", o.getVol().getVilleArrivee(),
                    "compagnie", o.getVol().getCompagnie(),
                    "classe", o.getVol().getClasse(),
                    "bagageInclus", o.getVol().getBagageInclus()
            ));

            candidat.put("hotel", Map.of(
                    "nom", o.getHotel().getNom(),
                    "pays", o.getHotel().getPays(),
                    "ville", o.getHotel().getVille(),
                    "categorie", o.getHotel().getCategorie(),
                    "services", Objects.toString(
                            o.getHotel().getServices(), "")
            ));

            candidat.put("circuit", Map.of(
                    "titre", o.getCircuit().getTitre(),
                    "pays", o.getCircuit().getPays(),
                    "destinations", Objects.toString(
                            o.getCircuit().getDestinations(), ""),
                    "type", Objects.toString(
                            o.getCircuit().getTypeCircuit(), ""),
                    "duree", o.getCircuit().getDuree(),
                    "programme", Objects.toString(
                            o.getCircuit().getProgramme(), "")
            ));

            candidats.add(candidat);
        }

        try {
            // 4. Préparer les préférences du voyageur
            Map<String, Object> preferences = new LinkedHashMap<>();
            preferences.put("budgetMax", request.getBudgetMax());
            preferences.put("destination", request.getDestination());
            preferences.put("typeCircuit", request.getTypeCircuit());
            preferences.put("nombreVoyageurs",
                    request.getNombreVoyageurs());

            String donnees = objectMapper.writeValueAsString(candidats);
            String criteres = objectMapper.writeValueAsString(preferences);

            // 5. Envoyer les données à Groq
            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of(
                                    "role", "system",
                                    "content",
                                    "Tu es le moteur de recommandation de SmartTravel. " +
                                            "Tu dois sélectionner au maximum 3 offres parmi " +
                                            "les offres fournies. Respecte les préférences " +
                                            "du voyageur. Ne crée jamais d'offre et " +
                                            "n'invente aucune information. " +
                                            "Retourne uniquement un JSON valide sous cette forme : " +
                                            "{\"recommendations\":[{\"idOffre\":1," +
                                            "\"raison\":\"Explication\"}]}. " +
                                            "Utilise uniquement les identifiants fournis. " +
                                            "Si aucune offre ne convient, retourne " +
                                            "{\"recommendations\":[]}."
                            ),
                            Map.of(
                                    "role", "user",
                                    "content",
                                    "Préférences du voyageur : " + criteres +
                                            "\nOffres disponibles : " + donnees
                            )
                    )
            );

            String rawResponse = restClient.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(String.class);

            // 6. Lire la réponse de Groq
            JsonNode response = objectMapper.readTree(rawResponse);

            String answer = response.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText();

            if (answer.isBlank()) {
                throw new RuntimeException(
                        "Aucune recommandation reçue de Groq."
                );
            }

            // Accepter également une réponse entourée de balises Markdown
            answer = answer.trim()
                    .replaceAll("^```(?:json)?\\s*", "")
                    .replaceAll("\\s*```$", "");

            JsonNode recommendations = objectMapper
                    .readTree(answer)
                    .path("recommendations");

            if (!recommendations.isArray()) {
                throw new RuntimeException(
                        "Format de recommandations invalide."
                );
            }

            // 7. Vérifier les identifiants avec les offres MySQL
            Map<Long, Offre> offresParId = offres.stream()
                    .collect(Collectors.toMap(
                            Offre::getIdOffre,
                            Function.identity()
                    ));

            List<AiRecommendationResponse> resultats =
                    new ArrayList<>();

            for (JsonNode item : recommendations) {

                if (resultats.size() >= 3) {
                    break;
                }

                long id = item.path("idOffre").asLong(-1);
                Offre offre = offresParId.get(id);

                // Ignorer tout identifiant inconnu ou dupliqué
                if (offre == null ||
                        resultats.stream().anyMatch(
                                r -> r.getIdOffre().equals(id))) {
                    continue;
                }

                AiRecommendationResponse dto =
                        new AiRecommendationResponse();

                dto.setIdOffre(offre.getIdOffre());
                dto.setNomOffre(offre.getNomOffre());
                dto.setDestination(offre.getCircuit().getPays());
                dto.setNomVol(offre.getVol().getNumeroVol());
                dto.setNomHotel(offre.getHotel().getNom());
                dto.setNomCircuit(offre.getCircuit().getTitre());

                // Prix et disponibilité proviennent toujours de MySQL
                dto.setPrixTotal(offre.getPrixTotal());
                dto.setDateDebut(offre.getDateDebut());
                dto.setDateFin(offre.getDateFin());
                dto.setNombrePlaces(offre.getNombrePlaces());

                dto.setRaisonRecommandation(
                        item.path("raison").asText(
                                "Cette offre correspond à vos préférences.")
                );

                resultats.add(dto);
            }

            return resultats;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de la génération des recommandations : "
                            + e.getMessage(), e
            );
        }
    }
}
