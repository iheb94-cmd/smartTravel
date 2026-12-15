package com.example.SmartTravel.service;

<<<<<<< HEAD
import com.example.SmartTravel.dto.AnnulationPreviewDto;
import com.example.SmartTravel.dto.ReservationResponse;
import com.example.SmartTravel.entity.Hotel;
=======
import com.example.SmartTravel.dto.ReservationResponse;
>>>>>>> origin/main
import com.example.SmartTravel.entity.Offre;
import com.example.SmartTravel.entity.Payment;
import com.example.SmartTravel.entity.Reservation;
import com.example.SmartTravel.entity.User;
<<<<<<< HEAD
import com.example.SmartTravel.entity.Vol;
import com.example.SmartTravel.enums.PaymentStatus;
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.enums.StatutReservation;
import com.example.SmartTravel.repository.HotelRepository;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.PaymentRepository;
import com.example.SmartTravel.repository.ReservationRepository;
import com.example.SmartTravel.repository.VolRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.RefundCreateParams;
import org.springframework.beans.factory.annotation.Value;
=======
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.ReservationRepository;
>>>>>>> origin/main
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
<<<<<<< HEAD
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
=======
import java.util.List;
>>>>>>> origin/main
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final OffreRepository offreRepository;
<<<<<<< HEAD
    private final VolRepository volRepository;
    private final HotelRepository hotelRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    public ReservationService(
            OffreRepository offreRepository,
            VolRepository volRepository,
            HotelRepository hotelRepository,
            ReservationRepository reservationRepository,
            PaymentRepository paymentRepository) {
        this.offreRepository = offreRepository;
        this.volRepository = volRepository;
        this.hotelRepository = hotelRepository;
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
=======
    private final ReservationRepository reservationRepository;

    public ReservationService(
            OffreRepository offreRepository,
            ReservationRepository reservationRepository) {
        this.offreRepository = offreRepository;
        this.reservationRepository = reservationRepository;
>>>>>>> origin/main
    }

    @Transactional
    public Reservation createReservation(User user, Offre offre, Payment payment, int quantite, int nombreChambres, String remarque) {
<<<<<<< HEAD
        if (quantite < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La quantité doit être au moins égale à 1");
        }
        if (nombreChambres < 1 || nombreChambres > quantite) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nombre de chambres doit être entre 1 et le nombre de personnes");
        }

        Offre o = offreRepository.findByIdForUpdate(offre.getIdOffre())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));

        if (o.getStatut() != StatutOffre.DISPONIBLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette offre n'est plus disponible");
        }
        if (o.getNombrePlaces() == null || o.getNombrePlaces() < quantite) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le nombre de places de l'offre est insuffisant");
        }

        Long offreId = o.getIdOffre();
        Long volId = o.getVol().getIdVol();
        Long hotelId = o.getHotel().getIdHotel();

        // Décrémentation de l'offre
        o.setNombrePlaces(o.getNombrePlaces() - quantite);
        if (o.getNombrePlaces() <= 0) {
            o.setNombrePlaces(0);
            o.setStatut(StatutOffre.COMPLET);
        }
        offreRepository.saveAndFlush(o);

        // Décrémentation atomique du vol et de l'hôtel
        int volUpdated = volRepository.decrementPlaces(volId, quantite);
        if (volUpdated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le nombre de places du vol est insuffisant");
        }

        int hotelUpdated = hotelRepository.decrementChambres(hotelId, nombreChambres);
        if (hotelUpdated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le nombre de chambres de l'hôtel est insuffisant");
        }

        // Recharger le vol et l'hôtel pour vérifier et mettre à jour leurs statuts
        Vol vol = volRepository.findById(volId).orElse(null);
        if (vol != null) {
            if (vol.getNombrePlaces() <= 0) {
                vol.setNombrePlaces(0);
                vol.setStatut(StatutOffre.COMPLET);
                volRepository.saveAndFlush(vol);
                offreRepository.updateStatutByVol(volId, StatutOffre.COMPLET);
            } else {
                offreRepository.capPlacesByVol(volId, vol.getNombrePlaces());
                offreRepository.markCompletByVol(volId);
            }
        }

        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel != null) {
            if (hotel.getNombreChambres() != null && hotel.getNombreChambres() <= 0) {
                hotel.setNombreChambres(0);
                hotel.setStatut(StatutOffre.COMPLET);
                hotelRepository.saveAndFlush(hotel);
                offreRepository.updateStatutByHotel(hotelId, StatutOffre.COMPLET);
            }
        }
=======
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
>>>>>>> origin/main

        Reservation reservation = new Reservation();
        reservation.setPayment(payment);
        reservation.setUser(user);
<<<<<<< HEAD
        reservation.setOffre(offreRepository.getReferenceById(offreId));
        reservation.setQuantite(quantite);
        reservation.setNombreChambres(nombreChambres);
        reservation.setRemarque(remarque);
        reservation.setStatut(StatutReservation.ACTIVE);
=======
        reservation.setOffre(o);
        reservation.setQuantite(quantite);
        reservation.setNombreChambres(nombreChambres);
        reservation.setRemarque(remarque);
>>>>>>> origin/main
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
<<<<<<< HEAD
    public AnnulationPreviewDto getAnnulationPreview(Long reservationId, String userEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));

        if (!reservation.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul le propriétaire de la réservation peut consulter l'annulation");
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette réservation est déjà annulée");
        }

        LocalDate dateDebut = reservation.getOffre().getDateDebut();
        LocalDate now = LocalDate.now();

        if (!now.isBefore(dateDebut)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'offre a déjà commencé, l'annulation est impossible");
        }

        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(now, dateDebut);
        int fraisPourcent = (daysBetween > 7) ? 0 : 10;

        Payment payment = reservation.getPayment();
        String currencyCode = (payment != null && payment.getCurrency() != null) ? payment.getCurrency() : "TND";
        Currency currency = Currency.getInstance(currencyCode.toUpperCase(Locale.ROOT));

        BigDecimal montantTotal = BigDecimal.ZERO;
        if (payment != null && payment.getAmountMinorUnit() != null) {
            montantTotal = BigDecimal.valueOf(payment.getAmountMinorUnit(), currency.getDefaultFractionDigits());
        }

        BigDecimal montantFrais;
        BigDecimal montantRembourse;

        if (fraisPourcent == 0) {
            montantFrais = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            montantRembourse = montantTotal.setScale(2, RoundingMode.HALF_UP);
        } else {
            montantFrais = montantTotal.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
            montantRembourse = montantTotal.subtract(montantFrais).setScale(2, RoundingMode.HALF_UP);
        }

        return AnnulationPreviewDto.builder()
                .fraisPourcent(fraisPourcent)
                .montantFrais(montantFrais)
                .montantRembourse(montantRembourse)
                .devise(currencyCode.toUpperCase(Locale.ROOT))
                .build();
    }

    @Transactional
    public ReservationResponse annulerReservation(Long reservationId, String userEmail) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));

        if (!reservation.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul le propriétaire de la réservation peut l'annuler");
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette réservation est déjà annulée");
        }

        LocalDate dateDebut = reservation.getOffre().getDateDebut();
        LocalDate now = LocalDate.now();

        if (!now.isBefore(dateDebut)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'offre a déjà commencé, l'annulation n'est plus possible");
        }

        AnnulationPreviewDto preview = getAnnulationPreview(reservationId, userEmail);

        Payment payment = reservation.getPayment();
        if (payment == null || payment.getPaymentIntentId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Paiement introuvable pour cette réservation");
        }

        Currency currency = Currency.getInstance(preview.getDevise().toUpperCase(Locale.ROOT));
        int fractionDigits = currency.getDefaultFractionDigits();

        long refundAmountMinorUnit = preview.getMontantRembourse()
                .movePointRight(fractionDigits)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        RefundCreateParams params = RefundCreateParams.builder()
                .setPaymentIntent(payment.getPaymentIntentId())
                .setAmount(refundAmountMinorUnit)
                .build();

        try {
            RequestOptions options = RequestOptions.builder().setApiKey(stripeSecretKey).build();
            Refund.create(params, options);
        } catch (StripeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Échec du remboursement auprès de Stripe: " + e.getMessage(), e);
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        reservation.setStatut(StatutReservation.ANNULEE);
        reservation.setAnnuleeAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        // Restitution du stock avec verrous pessimistes
        Offre o = offreRepository.findByIdForUpdate(reservation.getOffre().getIdOffre())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));
        Vol vol = volRepository.findByIdForUpdate(o.getVol().getIdVol())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vol introuvable"));
        Hotel hotel = hotelRepository.findByIdForUpdate(o.getHotel().getIdHotel())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hôtel introuvable"));

        o.setNombrePlaces(o.getNombrePlaces() + reservation.getQuantite());
        vol.setNombrePlaces(vol.getNombrePlaces() + reservation.getQuantite());
        if (hotel.getNombreChambres() != null) {
            hotel.setNombreChambres(hotel.getNombreChambres() + reservation.getNombreChambres());
        }

        offreRepository.saveAndFlush(o);
        volRepository.saveAndFlush(vol);
        hotelRepository.saveAndFlush(hotel);

        // Réouverture des offres COMPLET -> DISPONIBLE
        offreRepository.reopenByVol(vol.getIdVol());
        offreRepository.reopenByHotel(hotel.getIdHotel());
        offreRepository.reopenByCircuit(o.getCircuit().getIdCircuit());

        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getUserReservations(String email) {
        return reservationRepository.findByUser_EmailOrderByCreatedAtDesc(email).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllWithDetails()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReservationResponse toResponse(Reservation r) {
        Payment p = r.getPayment();

        BigDecimal montant = null;
        if (p != null && p.getAmountMinorUnit() != null && p.getCurrency() != null) {
            montant = BigDecimal.valueOf(
                    p.getAmountMinorUnit(),
                    java.util.Currency.getInstance(p.getCurrency()).getDefaultFractionDigits());
        }

        return ReservationResponse.builder()
                .id(r.getId())
                .offreId(r.getOffre().getIdOffre())
                .nomOffre(r.getOffre().getNomOffre())
                .quantite(r.getQuantite())
                .nombreChambres(r.getNombreChambres())
                .remarque(r.getRemarque())
                .montantTotal(montant)
                .paymentRef(p != null ? p.getPaymentRef() : null)
                .paymentStatus(p != null && p.getStatus() != null ? p.getStatus().name() : null)
                .currency(p != null ? p.getCurrency() : null)
                .statut(r.getStatut() != null ? r.getStatut().name() : StatutReservation.ACTIVE.name())
                .annuleeAt(r.getAnnuleeAt())
                .dateDebut(r.getOffre() != null ? r.getOffre().getDateDebut() : null)
                .createdAt(r.getCreatedAt())
                .userNom(r.getUser() != null ? r.getUser().getNom() : null)
                .userPrenom(r.getUser() != null ? r.getUser().getPrenom() : null)
                .userEmail(r.getUser() != null ? r.getUser().getEmail() : null)
                .build();
    }
=======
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
>>>>>>> origin/main
}
