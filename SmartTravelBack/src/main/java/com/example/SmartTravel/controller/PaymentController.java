package com.example.SmartTravel.controller;

import com.example.SmartTravel.dto.ConfirmPaymentRequest;
import com.example.SmartTravel.dto.CreatePaymentIntentRequest;
import com.example.SmartTravel.dto.PaymentResponse;
import com.example.SmartTravel.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent")
    public ResponseEntity<PaymentResponse> createPaymentIntent(
            @Valid @RequestBody CreatePaymentIntentRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                paymentService.createPaymentIntent(request, authentication.getName()));
    }

    @PostMapping("/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(
            @Valid @RequestBody ConfirmPaymentRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                paymentService.confirmPayment(request, authentication.getName()));
    }
}
