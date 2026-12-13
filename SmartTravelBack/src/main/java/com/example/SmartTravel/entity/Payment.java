package com.example.SmartTravel.entity;

import com.example.SmartTravel.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_ref", unique = true, length = 64, nullable = false)
    private String paymentRef;

    @Column(name = "payment_intent_id", unique = true, length = 255)
    private String paymentIntentId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @Column(name = "amount_millimes", nullable = false)
    private Long amountMinorUnit;

    @Column(name = "quantite", nullable = false, columnDefinition = "integer default 1")
    private Integer quantite = 1;

    @Column(name = "nombre_chambres", nullable = false, columnDefinition = "integer default 1")
    private Integer nombreChambres = 1;

    @Column(name = "remarque", length = 1000)
    private String remarque;

    @Column(nullable = false, length = 3)
    private String currency = "TND";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
