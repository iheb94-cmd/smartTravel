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
import androidx.navigation.fragment.findNavController
import com.isetr.smarttravel.R
import com.isetr.smarttravel.data.local.SessionManager
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.databinding.FragmentPaiementCarteBinding
import com.isetr.smarttravel.ui.auth.UiState
import com.isetr.smarttravel.ui.payment.PaymentViewModel
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import kotlinx.coroutines.launch
import java.util.Locale

class PaiementCarteFragment : Fragment(R.layout.fragment_paiement_carte) {

    private val paymentViewModel: PaymentViewModel by activityViewModels()

    private val offreId by lazy { requireArguments().getInt("offreId").toLong() }
    private val nomOffre by lazy { requireArguments().getString("nomOffre").orEmpty() }
    private val quantite by lazy { requireArguments().getInt("quantite", 1) }
    private val nombreChambres by lazy { requireArguments().getInt("nombreChambres", 1) }
    private val montantTotal by lazy { requireArguments().getDouble("montantTotal", 0.0) }
    private val remarque by lazy { requireArguments().getString("remarque") }

    private lateinit var paymentSheet: PaymentSheet
    private var activePaymentIntentId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentPaiementCarteBinding.bind(view)
        paymentSheet = PaymentSheet(this, ::onPaymentSheetResult)

        b.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.tvNomOffre.text = nomOffre
        b.tvMontantTotal.text = String.format(Locale.US, "%.2f TND", montantTotal)

        b.btnPayNow.setOnClickListener {
            if (!SessionManager(requireContext()).isLoggedIn()) {
                Toast.makeText(requireContext(), "Connectez-vous pour payer", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.loginFragment)
                return@setOnClickListener
            }

            val pendingIntentId = activePaymentIntentId
            if (pendingIntentId != null) {
                paymentViewModel.confirmPayment(pendingIntentId)
            } else {
                paymentViewModel.createIntent(
                    CreatePaymentIntentRequest(
                        offreId = offreId,
                        quantite = quantite,
                        nombreChambres = nombreChambres,
                        remarque = remarque
                    )
                )
            }
        }

        // Observer Intent Creation
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.intentState.collect { state ->
                    val isLoading = state is UiState.Loading
                    b.progressPay.isVisible = isLoading
                    b.btnPayNow.isEnabled = !isLoading
                    b.btnPayNow.text = if (isLoading) "PRÉPARATION..." else "CONTINUER VERS LE PAIEMENT SÉCURISÉ"

                    when (state) {
                        is UiState.Success -> {
                            val resp = state.data
                            val clientSecret = resp.clientSecret
                            val pubKey = resp.publishableKey
                            activePaymentIntentId = resp.paymentIntentId

                            if (clientSecret.isNullOrBlank() || pubKey.isNullOrBlank()) {
                                Toast.makeText(requireContext(), "Données de paiement incomplètes", Toast.LENGTH_LONG).show()
                                paymentViewModel.resetPaymentState()
                            } else {
                                PaymentConfiguration.init(requireContext(), pubKey)
                                paymentViewModel.resetPaymentState()
                                paymentSheet.presentWithPaymentIntent(
                                    clientSecret,
                                    PaymentSheet.Configuration.Builder("SmartTravel").build()
                                )
                            }
                        }

                        is UiState.Error -> {
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                            if (state.message.contains("Session expirée", ignoreCase = true)) {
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

        // Observer Payment Confirmation Result
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.paymentState.collect { state ->
                    val isLoading = state is UiState.Loading
                    if (isLoading) {
                        b.progressPay.isVisible = true
                        b.btnPayNow.isEnabled = false
                        b.btnPayNow.text = "CONFIRMATION..."
                    }

                    when (state) {
                        is UiState.Success -> {
                            activePaymentIntentId = null
                            val res = state.data
                            val args = Bundle().apply {
                                putString("paymentStatus", res.status ?: "PAID")
                                putString("message", res.message)
                                putString("paymentRef", res.paymentRef)
                                putString("nomOffre", nomOffre)
                                putDouble("montantTotal", montantTotal)
                            }
                            paymentViewModel.resetPaymentState()
                            findNavController().navigate(R.id.paymentResultFragment, args)
                        }

                        is UiState.Error -> {
                            activePaymentIntentId = null
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                            if (state.message.contains("Session expirée", ignoreCase = true)) {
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

    private fun onPaymentSheetResult(result: PaymentSheetResult) {
        when (result) {
            is PaymentSheetResult.Completed -> {
                val intentId = activePaymentIntentId
                if (intentId == null) {
                    Toast.makeText(requireContext(), "Paiement réussi", Toast.LENGTH_SHORT).show()
                    paymentViewModel.resetPaymentState()
                } else {
                    paymentViewModel.confirmPayment(intentId)
                }
            }
            is PaymentSheetResult.Canceled -> {
                activePaymentIntentId = null
                paymentViewModel.resetPaymentState()
                Toast.makeText(requireContext(), "Paiement annulé", Toast.LENGTH_SHORT).show()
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
