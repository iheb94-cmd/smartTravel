package com.example.SmartTravel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
<<<<<<< HEAD
import java.time.LocalDate;
=======
>>>>>>> origin/main
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private Long offreId;
    private String nomOffre;
    private Integer quantite;
    private Integer nombreChambres;
    private String options;
    private String remarque;
    private BigDecimal montantTotal;
    private String paymentRef;
    private String paymentStatus;
    private String currency;
<<<<<<< HEAD
    private String statut;
    private LocalDateTime annuleeAt;
    private LocalDate dateDebut;
    private LocalDateTime createdAt;
    private String userNom;
    private String userPrenom;
    private String userEmail;
=======
    private LocalDateTime createdAt;
>>>>>>> origin/main
}
