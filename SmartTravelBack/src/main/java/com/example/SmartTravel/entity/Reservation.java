package com.example.SmartTravel.entity;

<<<<<<< HEAD
import com.example.SmartTravel.enums.StatutReservation;
=======
>>>>>>> origin/main
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @Column(name = "quantite", nullable = false)
    private Integer quantite;

    @Column(name = "nombre_chambres")
    private Integer nombreChambres;

    @Column(name = "remarque", length = 1000)
    private String remarque;

<<<<<<< HEAD
    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutReservation statut = StatutReservation.ACTIVE;

    @Column(name = "annulee_at")
    private LocalDateTime annuleeAt;

=======
>>>>>>> origin/main
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
<<<<<<< HEAD
        if (statut == null) {
            statut = StatutReservation.ACTIVE;
        }
=======
>>>>>>> origin/main
    }
}
