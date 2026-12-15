package com.isetr.smarttravel.data.model

data class CreatePaymentIntentRequest(
    val offreId: Long,
    val quantite: Int = 1,
    val nombreChambres: Int = 1,
    val remarque: String? = null
)

data class ConfirmPaymentRequest(
    val paymentIntentId: String
)

data class PaymentResponse(
    val paymentRef: String? = null,
    val paymentIntentId: String? = null,
    val clientSecret: String? = null,
    val amountMinorUnit: Long? = null,
    val currency: String? = null,
    val publishableKey: String? = null,
    val status: String? = null,
    val reservationId: Long? = null,
    val message: String? = null
)

<<<<<<< HEAD
data class AnnulationPreviewResponse(
    val fraisPourcent: Int,
    val montantFrais: Double,
    val montantRembourse: Double,
    val devise: String? = "TND"
)

=======
>>>>>>> origin/main
data class ReservationResponse(
    val id: Int,
    val offreId: Int,
    val nomOffre: String?,
    val quantite: Int,
    val nombreChambres: Int?,
    val remarque: String?,
    val montantTotal: Double?,
    val currency: String? = "TND",
    val paymentRef: String?,
    val paymentStatus: String?,
<<<<<<< HEAD
    val statut: String? = "ACTIVE",
    val annuleeAt: String? = null,
    val dateDebut: String? = null,
=======
>>>>>>> origin/main
    val createdAt: String?
)
