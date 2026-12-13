package com.example.SmartTravel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreatePaymentIntentRequest {

    @NotNull(message = "L'offre est obligatoire")
    private Long offreId;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être au moins égale à 1")
    private Integer quantite = 1;

    @NotNull(message = "Le nombre de chambres doit être au moins égal à 1")
    @Min(value = 1, message = "Le nombre de chambres doit être au moins égal à 1")
    private Integer nombreChambres = 1;

    @Size(max = 1000, message = "La remarque ne peut pas dépasser 1000 caractères")
    private String remarque;
}
