package com.isetr.smarttravel.ui.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.isetr.smarttravel.R
import com.isetr.smarttravel.data.local.SessionManager
import com.isetr.smarttravel.data.model.AnnulationPreviewResponse
import com.isetr.smarttravel.data.model.ReservationResponse
import com.isetr.smarttravel.databinding.FragmentMesReservationsBinding
import com.isetr.smarttravel.databinding.ItemReservationBinding
import com.isetr.smarttravel.ui.auth.UiState
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class MesReservationsFragment : Fragment(R.layout.fragment_mes_reservations) {

    private val paymentViewModel: PaymentViewModel by activityViewModels()

    private var pendingCancelReservationId: Long? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentMesReservationsBinding.bind(view)

        val adapter = ReservationsAdapter { reservation ->
            pendingCancelReservationId = reservation.id.toLong()
            paymentViewModel.getAnnulationPreview(reservation.id.toLong())
        }

        b.recyclerReservations.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerReservations.adapter = adapter

        b.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        paymentViewModel.loadMyReservations()

        // Observer la liste des réservations
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.reservationsState.collect { state ->
                    b.progress.isVisible = state is UiState.Loading

                    when (state) {
                        is UiState.Success -> {
                            val activeReservations = state.data.filter {
                                it.statut == null ||
                                        it.statut.equals("ACTIVE", ignoreCase = true)
                            }

                            adapter.submitList(activeReservations)
                            b.tvEmpty.isVisible = activeReservations.isEmpty()
                            b.recyclerReservations.isVisible =
                                activeReservations.isNotEmpty()
                        }

                        is UiState.Error -> {
                            b.tvEmpty.isVisible = false
                            b.recyclerReservations.isVisible = false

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
                        }

                        else -> Unit
                    }
                }
            }
        }

        // Observer l'aperçu de l'annulation
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.cancelPreviewState.collect { state ->
                    b.progress.isVisible = state is UiState.Loading

                    when (state) {
                        is UiState.Success -> {
                            val preview = state.data
                            val resId = pendingCancelReservationId

                            if (resId != null) {
                                showCancelConfirmationDialog(resId, preview)
                            }

                            paymentViewModel.resetCancelState()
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
                                SessionManager(requireContext()).clear()
                                findNavController().navigate(R.id.loginFragment)
                            }

                            paymentViewModel.resetCancelState()
                        }

                        else -> Unit
                    }
                }
            }
        }

        // Observer le résultat de l'annulation
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.cancelState.collect { state ->
                    b.progress.isVisible = state is UiState.Loading

                    when (state) {
                        is UiState.Success -> {
                            pendingCancelReservationId = null

                            Toast.makeText(
                                requireContext(),
                                "Réservation annulée avec succès",
                                Toast.LENGTH_LONG
                            ).show()

                            paymentViewModel.resetCancelState()
                            paymentViewModel.loadMyReservations()
                        }

                        is UiState.Error -> {
                            pendingCancelReservationId = null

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

                            paymentViewModel.resetCancelState()
                        }

                        else -> Unit
                    }
                }
            }
        }
    }

    private fun showCancelConfirmationDialog(
        reservationId: Long,
        preview: AnnulationPreviewResponse
    ) {
        val message = if (preview.fraisPourcent == 0) {
            "Annulation gratuite, remboursement intégral de " +
                    String.format(
                        Locale.US,
                        "%.2f %s",
                        preview.montantRembourse,
                        preview.devise ?: "TND"
                    ) +
                    ".\nConfirmer l'annulation ?"
        } else {
            String.format(
                Locale.US,
                "Il reste 7 jours ou moins : %d %% de frais seront retenus (%.2f %s). Vous serez remboursé de %.2f %s.\nConfirmer ?",
                preview.fraisPourcent,
                preview.montantFrais,
                preview.devise ?: "TND",
                preview.montantRembourse,
                preview.devise ?: "TND"
            )
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Annulation de la réservation")
            .setMessage(message)
            .setPositiveButton("Confirmer") { dialog, _ ->
                dialog.dismiss()
                paymentViewModel.annulerReservation(reservationId)
            }
            .setNegativeButton("Annuler") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private class ReservationsAdapter(
        private val onAnnulerClick: (ReservationResponse) -> Unit
    ) : RecyclerView.Adapter<ReservationViewHolder>() {

        private var reservations: List<ReservationResponse> = emptyList()

        fun submitList(items: List<ReservationResponse>) {
            reservations = items
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ReservationViewHolder {
            val binding = ItemReservationBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ReservationViewHolder(binding, onAnnulerClick)
        }

        override fun onBindViewHolder(
            holder: ReservationViewHolder,
            position: Int
        ) {
            holder.bind(reservations[position])
        }

        override fun getItemCount(): Int = reservations.size
    }

    private class ReservationViewHolder(
        private val b: ItemReservationBinding,
        private val onAnnulerClick: (ReservationResponse) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {

        fun bind(r: ReservationResponse) {
            val amountStr = r.montantTotal?.let {
                String.format(Locale.US, "%.2f %s", it, r.currency ?: "TND")
            } ?: "-"

            b.tvNomOffre.text = r.nomOffre ?: "Offre"
            b.tvStatus.text = r.statut ?: r.paymentStatus ?: "ACTIVE"

            b.tvDetails.text =
                "Personnes : ${r.quantite} · Chambres : ${r.nombreChambres ?: 1}" +
                        (r.paymentRef?.let { "\nRéférence : $it" } ?: "")

            b.tvDate.text = r.createdAt.orEmpty()
            b.tvMontant.text = amountStr

            val isOfferStarted = hasOfferStarted(r.dateDebut)
            val isActive =
                r.statut == null || r.statut.equals("ACTIVE", ignoreCase = true)

            b.btnAnnuler.isVisible = isActive && !isOfferStarted
            b.btnAnnuler.setOnClickListener {
                onAnnulerClick(r)
            }
        }

        private fun hasOfferStarted(dateStr: String?): Boolean {
            if (dateStr.isNullOrBlank()) return false

            return try {
                val parts = dateStr.split("-")

                if (parts.size >= 3) {
                    val year = parts[0].toInt()
                    val month = parts[1].toInt()
                    val day = parts[2].substring(0, 2).toInt()

                    val calOffer = Calendar.getInstance().apply {
                        set(year, month - 1, day, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    val calToday = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    !calToday.before(calOffer)
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }
}
