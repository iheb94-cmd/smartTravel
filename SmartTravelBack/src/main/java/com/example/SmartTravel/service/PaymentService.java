
package com.example.SmartTravel.service;

import com.example.SmartTravel.dto.ConfirmPaymentRequest;
import com.example.SmartTravel.dto.CreatePaymentIntentRequest;
import com.example.SmartTravel.dto.PaymentResponse;
import com.example.SmartTravel.entity.Hotel;
import com.example.SmartTravel.entity.Offre;
import com.example.SmartTravel.entity.Payment;
import com.example.SmartTravel.entity.Reservation;
import com.example.SmartTravel.entity.User;
import com.example.SmartTravel.entity.Vol;
import com.example.SmartTravel.enums.PaymentStatus;
import com.example.SmartTravel.enums.StatutOffre;
import com.example.SmartTravel.repository.HotelRepository;
import com.example.SmartTravel.repository.OffreRepository;
import com.example.SmartTravel.repository.PaymentRepository;
import com.example.SmartTravel.repository.ReservationRepository;
import com.example.SmartTravel.repository.UserRepository;
import com.example.SmartTravel.repository.VolRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OffreRepository offreRepository;
    private final VolRepository volRepository;
    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    @Value("${stripe.publishable-key:}")
    private String stripePublishableKey;

    @Value("${stripe.currency:tnd}")
    private String stripeCurrency;

    public PaymentService(
            PaymentRepository paymentRepository,
            OffreRepository offreRepository,
            VolRepository volRepository,
            HotelRepository hotelRepository,
            UserRepository userRepository,
            ReservationRepository reservationRepository,
            ReservationService reservationService) {

        this.paymentRepository = paymentRepository;
        this.offreRepository = offreRepository;
        this.volRepository = volRepository;
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
    }

    @Transactional
    public PaymentResponse createPaymentIntent(
            CreatePaymentIntentRequest request, String email) {

        validateStripeConfiguration();

        if (request.getQuantite() == null || request.getQuantite() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La quantité doit être au moins égale à 1"
            );
        }

        int nombreChambres = request.getNombreChambres() == null
                ? 1
                : request.getNombreChambres();

        if (nombreChambres < 1 || nombreChambres > request.getQuantite()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le nombre de chambres doit être compris entre 1 et le nombre de personnes"
            );
        }

        User user = findUser(email);

        Offre offre = offreRepository.findByIdForUpdate(request.getOffreId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offre introuvable"
                ));

        Vol vol = volRepository.findByIdForUpdate(offre.getVol().getIdVol())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vol introuvable"
                ));

        Hotel hotel = hotelRepository.findByIdForUpdate(offre.getHotel().getIdHotel())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hôtel introuvable"
                ));

        ensureAvailability(
                offre, vol, hotel, request.getQuantite(), nombreChambres
        );

        Currency currency = getCurrency();

        long amountMinorUnit = calculateAmountMinorUnit(
                offre.getPrixTotal(), request.getQuantite(), currency
        );

        String paymentRef = "PAY-" +
                UUID.randomUUID().toString().replace("-", "")
                        .substring(0, 16).toUpperCase(Locale.ROOT);

        Payment payment = new Payment();
        payment.setPaymentRef(paymentRef);
        payment.setUser(user);
        payment.setOffre(offre);
        payment.setAmountMinorUnit(amountMinorUnit);
        payment.setQuantite(request.getQuantite());
        payment.setNombreChambres(nombreChambres);
        payment.setRemarque(request.getRemarque());
        payment.setCurrency(currency.getCurrencyCode());

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountMinorUnit)
                .setCurrency(currency.getCurrencyCode().toLowerCase(Locale.ROOT))
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build()
                )
                .putMetadata("paymentRef", paymentRef)
                .putMetadata("userId", String.valueOf(user.getId()))
                .putMetadata("offreId", String.valueOf(offre.getIdOffre()))
                .build();

        PaymentIntent paymentIntent;

        try {
            paymentIntent = PaymentIntent.create(
                    params, stripeRequestOptions(paymentRef)
            );
        } catch (StripeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Stripe n'a pas pu créer l'intention de paiement",
                    e
            );
        }

        if (paymentIntent.getId() == null ||
                paymentIntent.getClientSecret() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Stripe a retourné une intention de paiement incomplète"
            );
        }

        payment.setPaymentIntentId(paymentIntent.getId());
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return PaymentResponse.builder()
                .paymentRef(paymentRef)
                .paymentIntentId(paymentIntent.getId())
                .clientSecret(paymentIntent.getClientSecret())
                .amountMinorUnit(amountMinorUnit)
                .currency(currency.getCurrencyCode())
                .publishableKey(stripePublishableKey)
                .status(PaymentStatus.PENDING.name())
                .message("Intention de paiement créée")
                .build();
    }

    @Transactional
    public PaymentResponse confirmPayment(
            ConfirmPaymentRequest request, String email) {

        validateStripeConfiguration();

        User user = findUser(email);

        Payment payment = paymentRepository
                .findByPaymentIntentIdForUpdate(request.getPaymentIntentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Paiement introuvable"
                ));

        if (!payment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Paiement introuvable"
            );
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            Reservation reservation = reservationRepository
                    .findByPayment_Id(payment.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "La réservation liée au paiement est introuvable"
                    ));

            return response(
                    payment,
                    reservation.getId(),
                    "Paiement et réservation déjà confirmés"
            );
        }

        PaymentIntent paymentIntent;

        try {
            paymentIntent = PaymentIntent.retrieve(
                    request.getPaymentIntentId(),
                    stripeRequestOptions(null)
            );
        } catch (StripeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Impossible de vérifier le paiement auprès de Stripe",
                    e
            );
        }

        String expectedCurrency =
                payment.getCurrency().toLowerCase(Locale.ROOT);

        if (!payment.getPaymentIntentId().equals(paymentIntent.getId())
                || !payment.getAmountMinorUnit().equals(paymentIntent.getAmount())
                || !expectedCurrency.equals(paymentIntent.getCurrency())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Les informations du paiement Stripe ne correspondent pas"
            );
        }

        if (!"succeeded".equals(paymentIntent.getStatus())) {
            if ("canceled".equals(paymentIntent.getStatus())) {
                payment.setStatus(PaymentStatus.CANCELLED);
                paymentRepository.save(payment);
            }

            return response(
                    payment, null, "Paiement non confirmé par Stripe"
            );
        }

        Reservation reservation = reservationService.createReservation(
                payment.getUser(),
                payment.getOffre(),
                payment,
                payment.getQuantite(),
                payment.getNombreChambres(),
                payment.getRemarque()
        );

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        return response(
                payment,
                reservation.getId(),
                "Paiement réussi et réservation confirmée"
        );
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"
                ));
    }

    private void ensureAvailability(
            Offre offre,
            Vol vol,
            Hotel hotel,
            int quantite,
            int nombreChambres) {

        if (offre.getStatut() != StatutOffre.DISPONIBLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette offre n'est plus disponible"
            );
        }

        if (offre.getNombrePlaces() == null ||
                quantite > offre.getNombrePlaces()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nombre de places de l'offre insuffisant"
            );
        }

        if (vol.getNombrePlaces() == null ||
                quantite > vol.getNombrePlaces()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nombre de places du vol insuffisant"
            );
        }

        if (hotel.getNombreChambres() != null &&
                nombreChambres > hotel.getNombreChambres()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nombre de chambres de l'hôtel insuffisant"
            );
        }
    }

    private long calculateAmountMinorUnit(
            BigDecimal unitPrice, Integer quantite, Currency currency) {

        int fractionDigits = currency.getDefaultFractionDigits();

        if (unitPrice == null || quantite == null ||
                fractionDigits < 0 || fractionDigits > 3) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Prix ou devise invalide"
            );
        }

        try {
            long amount = unitPrice.multiply(BigDecimal.valueOf(quantite))
                    .movePointRight(fractionDigits)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();

            if (amount <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Prix invalide"
                );
            }

            return amount;

        } catch (ArithmeticException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Montant du paiement invalide",
                    e
            );
        }
    }

    private Currency getCurrency() {
        try {
            return Currency.getInstance(
                    stripeCurrency.toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "La devise Stripe configurée est invalide",
                    e
            );
        }
    }

    private void validateStripeConfiguration() {
        if (stripeSecretKey == null ||
                !stripeSecretKey.startsWith("sk_test_") ||
                stripeSecretKey.contains("REPLACE_WITH") ||
                stripePublishableKey == null ||
                !stripePublishableKey.startsWith("pk_test_") ||
                stripePublishableKey.contains("REPLACE_WITH")) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Configurez les clés de test Stripe dans application.properties"
            );
        }

        getCurrency();
    }

    private RequestOptions stripeRequestOptions(String idempotencyKey) {
        RequestOptions.RequestOptionsBuilder builder =
                RequestOptions.builder().setApiKey(stripeSecretKey);

        if (idempotencyKey != null) {
            builder.setIdempotencyKey(idempotencyKey);
        }

        return builder.build();
    }

    private PaymentResponse response(
            Payment payment, Long reservationId, String message) {

        return PaymentResponse.builder()
                .paymentRef(payment.getPaymentRef())
                .paymentIntentId(payment.getPaymentIntentId())
                .amountMinorUnit(payment.getAmountMinorUnit())
                .currency(payment.getCurrency())
                .status(payment.getStatus().name())
                .reservationId(reservationId)
                .message(message)
                .build();
    }
}
