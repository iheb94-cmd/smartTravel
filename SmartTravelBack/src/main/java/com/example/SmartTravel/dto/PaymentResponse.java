package com.example.SmartTravel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private String paymentRef;
    private String paymentIntentId;
    private String clientSecret;
    private Long amountMinorUnit;
    private String currency;
    private String publishableKey;
    private String status;
    private Long reservationId;
    private String message;
}
