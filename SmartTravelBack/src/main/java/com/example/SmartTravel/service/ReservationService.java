package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.ReservationResponse;
import com.example.SmartTravel.entity.Offre;
import com.example.SmartTravel.entity.Payment;
import com.example.SmartTravel.entity.Reservation;
import com.example.SmartTravel.entity.User;
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final OffreRepository offreRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(
            OffreRepository offreRepository,
            ReservationRepository reservationRepository) {
        this.offreRepository = offreRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public Reservation createReservation(User user, Offre offre, Payment payment, int quantite, int nombreChambres, String remarque) {
        Offre o = offreRepository.findByIdForUpdate(offre.getIdOffre())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));

        Integer placesDisponibles = o.getNombrePlaces();
        if (placesDisponibles == null || placesDisponibles < quantite) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le nombre de places disponibles est insuffisant");
        }

        o.setNombrePlaces(placesDisponibles - quantite);
        if (o.getNombrePlaces() == 0) {
            o.setStatut(StatutOffre.COMPLET);
        }
        offreRepository.save(o);

        Reservation reservation = new Reservation();
        reservation.setPayment(payment);
        reservation.setUser(user);
        reservation.setOffre(o);
        reservation.setQuantite(quantite);
        reservation.setNombreChambres(nombreChambres);
        reservation.setRemarque(remarque);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getUserReservations(String email) {
        return reservationRepository.findByUser_EmailOrderByCreatedAtDesc(email).stream()
                .map(r -> ReservationResponse.builder()
                        .id(r.getId())
                        .offreId(r.getOffre().getIdOffre())
                        .nomOffre(r.getOffre().getNomOffre())
                        .quantite(r.getQuantite())
                        .nombreChambres(r.getNombreChambres())
                        .remarque(r.getRemarque())
                        .montantTotal(r.getPayment() != null && r.getPayment().getAmountMinorUnit() != null
                                ? BigDecimal.valueOf(
                                        r.getPayment().getAmountMinorUnit(),
                                        java.util.Currency.getInstance(r.getPayment().getCurrency())
                                                .getDefaultFractionDigits())
                                : null)
                        .paymentRef(r.getPayment() != null ? r.getPayment().getPaymentRef() : null)
                        .paymentStatus(r.getPayment() != null ? r.getPayment().getStatus().name() : null)
                        .currency(r.getPayment() != null ? r.getPayment().getCurrency() : null)
                        .createdAt(r.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}
