
package com.isetr.smarttravel.ui.payment

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.isetr.smarttravel.R
import com.isetr.smarttravel.databinding.FragmentPaymentResultBinding
import java.util.Locale

class PaymentResultFragment : Fragment(R.layout.fragment_payment_result) {

    private val paymentStatus by lazy {
        requireArguments().getString("paymentStatus").orEmpty()
    }

    private val message by lazy {
        requireArguments().getString("message").orEmpty()
    }

    private val paymentRef by lazy {
        requireArguments().getString("paymentRef").orEmpty()
    }

    private val nomOffre by lazy {
        requireArguments().getString("nomOffre").orEmpty()
    }

    private val montantTotal by lazy {
        requireArguments().getDouble("montantTotal", 0.0)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentPaymentResultBinding.bind(view)
        b.progress.isVisible = false

        b.tvDetails.text = String.format(
            Locale.US,
            "Offre : %s\nMontant : %.2f TND\nRéférence : %s",
            if (nomOffre.isNotBlank()) nomOffre else "-",
            montantTotal,
            if (paymentRef.isNotBlank()) paymentRef else "-"
        )

        b.btnPrimary.isVisible = true
        b.btnSecondary.isVisible = true

        if (paymentStatus.equals("PAID", ignoreCase = true)) {
            style(b, "Réservation confirmée", "RÉUSSI", success = true)

            b.tvMessage.text = if (message.isNotBlank()) {
                message
            } else {
                "Votre paiement a été accepté et votre réservation est confirmée !"
            }

            b.btnPrimary.text = "VOIR MES RÉSERVATIONS"
            b.btnPrimary.setOnClickListener {
                findNavController().navigate(R.id.mesReservationsFragment)
            }

            b.btnSecondary.text = "RETOUR AUX OFFRES"
            b.btnSecondary.setOnClickListener {
                goToOffers()
            }

        } else {
            style(b, "Paiement échoué", "ÉCHOUÉ", success = false)

            b.tvMessage.text = if (message.isNotBlank()) {
                message
            } else {
                "Le paiement n'a pas pu être traité."
            }

            b.btnPrimary.text = "RÉESSAYER"
            b.btnPrimary.setOnClickListener {
                findNavController().popBackStack()
            }

            b.btnSecondary.text = "RETOUR AUX OFFRES"
            b.btnSecondary.setOnClickListener {
                goToOffers()
            }
        }
    }

    private fun style(
        b: FragmentPaymentResultBinding,
        title: String,
        badge: String,
        success: Boolean
    ) {
        val ctx = requireContext()

        b.tvTitle.text = title
        b.tvBadge.text = badge

        if (success) {
            b.cardBadge.setCardBackgroundColor(Color.parseColor("#E0F2F1"))
            b.tvBadge.setTextColor(ContextCompat.getColor(ctx, R.color.teal))
        } else {
            b.cardBadge.setCardBackgroundColor(
                ContextCompat.getColor(ctx, R.color.gray_light)
            )
            b.tvBadge.setTextColor(ContextCompat.getColor(ctx, R.color.navy))
        }
    }

    private fun goToOffers() {
        val nav = findNavController()

        if (!nav.popBackStack(R.id.offersFragment, false)) {
            nav.navigate(R.id.offersFragment)
        }
    }
}
