package com.example.SmartTravel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConfirmPaymentRequest {

    @NotBlank(message = "L'identifiant du paiement Stripe est obligatoire")
    @Size(max = 255)
    private String paymentIntentId;
}
