
package com.isetr.smarttravel.ui.offers

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.isetr.smarttravel.R
import com.isetr.smarttravel.data.local.SessionManager
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.databinding.FragmentReservationConfigBinding
import com.isetr.smarttravel.ui.auth.UiState
import com.isetr.smarttravel.ui.payment.PaymentViewModel
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import kotlinx.coroutines.launch
import java.util.Locale

class ReservationConfigFragment : Fragment(R.layout.fragment_reservation_config) {

    private val paymentViewModel: PaymentViewModel by activityViewModels()

    private val offreId by lazy {
        requireArguments().getInt("offreId")
    }

    private val nomOffre by lazy {
        requireArguments().getString("nomOffre").orEmpty()
    }

    private val prixTotalUnit by lazy {
        requireArguments().getDouble("prixTotal", 0.0)
    }

    private val nombrePlacesMax by lazy {
        requireArguments().getInt("nombrePlaces", 1)
    }

    private val rawChambresDisponibles by lazy {
        if (requireArguments().containsKey("chambresDisponibles")) {
            requireArguments().getInt("chambresDisponibles")
        } else if (requireArguments().containsKey("nombreChambresHotel")) {
            requireArguments().getInt("nombreChambresHotel")
        } else {
            null
        }
    }

    private val hasHotel by lazy {
        requireArguments().getBoolean("hasHotel", true)
    }

    private var quantite = 1
    private var nombreChambres = 1

    private lateinit var paymentSheet: PaymentSheet
    private var activePaymentIntentId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentReservationConfigBinding.bind(view)

        paymentSheet = PaymentSheet(this, ::onPaymentSheetResult)

        paymentViewModel.resetPaymentState()

        quantite = 1
        nombreChambres = 1

        b.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        b.tvNomOffre.text = nomOffre

        b.tvPrixUnitaire.text = String.format(
            Locale.US,
            "Prix unitaire : %.2f TND",
            prixTotalUnit
        )

        val maxPersons = maxOf(1, nombrePlacesMax)

        b.tvMaxPersons.text = "Places disponibles : $maxPersons"
        b.cardRooms.isVisible = hasHotel

        updateUi(b, maxPersons)

        // Compteur de personnes
        b.btnMinPersons.setOnClickListener {
            if (quantite > 1) {
                quantite--
                updateUi(b, maxPersons)
            }
        }

        b.btnPlusPersons.setOnClickListener {
            if (quantite < maxPersons) {
                quantite++
                updateUi(b, maxPersons)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Nombre maximum de places atteint",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Compteur de chambres
        b.btnMinRooms.setOnClickListener {
            if (nombreChambres > 1) {
                nombreChambres--
                updateUi(b, maxPersons)
            }
        }

        b.btnPlusRooms.setOnClickListener {
            val maxRooms = calculateMaxRooms()

            if (nombreChambres < maxRooms) {
                nombreChambres++
                updateUi(b, maxPersons)
            } else if (nombreChambres >= quantite) {
                Toast.makeText(
                    requireContext(),
                    "Le nombre de chambres ne peut pas dépasser le nombre de personnes",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Nombre maximum de chambres disponibles atteint",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Bouton de paiement
        b.btnProceedPayment.setOnClickListener {

            if (!SessionManager(requireContext()).isLoggedIn()) {
                Toast.makeText(
                    requireContext(),
                    "Connectez-vous pour réserver",
                    Toast.LENGTH_SHORT
                ).show()

                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }

            val maxRooms = calculateMaxRooms()

            if (hasHotel && nombreChambres > maxRooms) {
                nombreChambres = maxRooms
                updateUi(b, maxPersons)
            }

            if (hasHotel && nombreChambres > quantite) {
                Toast.makeText(
                    requireContext(),
                    "Le nombre de chambres ne peut pas dépasser le nombre de personnes",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val remarque = b.etRemarque.text
                ?.toString()
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

            paymentViewModel.createIntent(
                CreatePaymentIntentRequest(
                    offreId = offreId.toLong(),
                    quantite = quantite,
                    nombreChambres = if (hasHotel) nombreChambres else 1,
                    remarque = remarque
                )
            )
        }

        // Observer création du Payment Intent
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                paymentViewModel.intentState.collect { state ->

                    val isLoading = state is UiState.Loading

                    b.progressPay.isVisible = isLoading
                    b.btnProceedPayment.isEnabled = !isLoading
                    b.btnProceedPayment.text =
                        if (isLoading) "PRÉPARATION..."
                        else "PROCÉDER AU PAIEMENT"

                    when (state) {

                        is UiState.Success -> {
                            val resp = state.data
                            val clientSecret = resp.clientSecret
                            val pubKey = resp.publishableKey

                            activePaymentIntentId = resp.paymentIntentId

                            if (clientSecret.isNullOrBlank() || pubKey.isNullOrBlank()) {
                                Toast.makeText(
                                    requireContext(),
                                    "Données de paiement incomplètes",
                                    Toast.LENGTH_LONG
                                ).show()

                                paymentViewModel.resetPaymentState()
                            } else {
                                PaymentConfiguration.init(
                                    requireContext(),
                                    pubKey
                                )

                                paymentViewModel.resetPaymentState()

                                paymentSheet.presentWithPaymentIntent(
                                    clientSecret,
                                    PaymentSheet.Configuration.Builder("SmartTravel")
                                        .build()
                                )
                            }
                        }

                        is UiState.Error -> {
                            Toast.makeText(
                                requireContext(),
                                state.message,
                                Toast.LENGTH_LONG
                            ).show()

                            if (state.message.contains(
                                    "Session expirée",
                                    ignoreCase = true
                                )
                            ) {
                                activePaymentIntentId = null
                                SessionManager(requireContext()).clear()
                                findNavController().navigate(R.id.loginFragment)
                            }

                            paymentViewModel.resetPaymentState()
                        }

                        else -> {}
                    }
                }
            }
        }

        // Observer confirmation du paiement
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                paymentViewModel.paymentState.collect { state ->

                    val isLoading = state is UiState.Loading

                    if (isLoading) {
                        b.progressPay.isVisible = true
                        b.btnProceedPayment.isEnabled = false
                        b.btnProceedPayment.text = "CONFIRMATION..."
                    }

                    when (state) {

                        is UiState.Success -> {
                            activePaymentIntentId = null

                            val res = state.data
                            val totalAmount = prixTotalUnit * quantite

                            val args = Bundle().apply {
                                putString("paymentStatus", res.status ?: "PAID")
                                putString("message", res.message)
                                putString("paymentRef", res.paymentRef)
                                putString("nomOffre", nomOffre)
                                putDouble("montantTotal", totalAmount)
                            }

                            val navOptions = NavOptions.Builder()
                                .setPopUpTo(
                                    R.id.reservationConfigFragment,
                                    true
                                )
                                .build()

                            paymentViewModel.resetPaymentState()

                            findNavController().navigate(
                                R.id.paymentResultFragment,
                                args,
                                navOptions
                            )
                        }

                        is UiState.Error -> {
                            activePaymentIntentId = null

                            Toast.makeText(
                                requireContext(),
                                state.message,
                                Toast.LENGTH_LONG
                            ).show()

                            if (state.message.contains(
                                    "Session expirée",
                                    ignoreCase = true
                                )
                            ) {
                                SessionManager(requireContext()).clear()
                                findNavController().navigate(R.id.loginFragment)
                            }

                            paymentViewModel.resetPaymentState()
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun calculateMaxRooms(): Int {
        if (!hasHotel) return 1

        val hotelRooms = rawChambresDisponibles

        return if (hotelRooms == null) {
            quantite
        } else {
            maxOf(1, minOf(quantite, hotelRooms))
        }
    }

    private fun updateUi(
        b: FragmentReservationConfigBinding,
        maxPersons: Int
    ) {
        val maxRooms = calculateMaxRooms()

        if (nombreChambres > maxRooms) {
            nombreChambres = maxRooms
        }

        b.tvPersonsCount.text = quantite.toString()
        b.tvRoomsCount.text = nombreChambres.toString()

        b.btnMinPersons.isEnabled = quantite > 1
        b.btnPlusPersons.isEnabled = quantite < maxPersons

        b.btnMinRooms.isEnabled = hasHotel && nombreChambres > 1
        b.btnPlusRooms.isEnabled = hasHotel && nombreChambres < maxRooms

        val total = prixTotalUnit * quantite

        b.tvMontantTotal.text = String.format(
            Locale.US,
            "%.2f TND",
            total
        )
    }

    private fun onPaymentSheetResult(result: PaymentSheetResult) {
        when (result) {

            is PaymentSheetResult.Completed -> {
                val intentId = activePaymentIntentId

                if (intentId == null) {
                    Toast.makeText(
                        requireContext(),
                        "Référence du paiement introuvable",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    paymentViewModel.confirmPayment(intentId)
                }
            }

            is PaymentSheetResult.Canceled -> {
                activePaymentIntentId = null
                paymentViewModel.resetPaymentState()

                Toast.makeText(
                    requireContext(),
                    "Paiement annulé",
                    Toast.LENGTH_SHORT
                ).show()
            }

            is PaymentSheetResult.Failed -> {
                activePaymentIntentId = null
                paymentViewModel.resetPaymentState()

                Toast.makeText(
                    requireContext(),
                    result.error.localizedMessage ?: "Le paiement a échoué",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
