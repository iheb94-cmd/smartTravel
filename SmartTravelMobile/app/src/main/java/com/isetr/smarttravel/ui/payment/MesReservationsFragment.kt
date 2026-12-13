package com.isetr.smarttravel.ui.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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
import com.isetr.smarttravel.data.model.ReservationResponse
import com.isetr.smarttravel.databinding.FragmentMesReservationsBinding
import com.isetr.smarttravel.databinding.ItemReservationBinding
import com.isetr.smarttravel.ui.auth.UiState
import kotlinx.coroutines.launch
import java.util.Locale

class MesReservationsFragment : Fragment(R.layout.fragment_mes_reservations) {

    private val paymentViewModel: PaymentViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentMesReservationsBinding.bind(view)
        val adapter = ReservationsAdapter()

        b.recyclerReservations.layoutManager = LinearLayoutManager(requireContext())
        b.recyclerReservations.adapter = adapter
        b.btnBack.setOnClickListener { findNavController().popBackStack() }

        paymentViewModel.loadMyReservations()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                paymentViewModel.reservationsState.collect { state ->
                    b.progress.isVisible = state is UiState.Loading

                    when (state) {
                        is UiState.Success -> {
                            adapter.submitList(state.data)
                            b.tvEmpty.isVisible = state.data.isEmpty()
                            b.recyclerReservations.isVisible = state.data.isNotEmpty()
                        }

                        is UiState.Error -> {
                            b.tvEmpty.isVisible = false
                            b.recyclerReservations.isVisible = false
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()

                            if (state.message.contains("Session expirée", ignoreCase = true)) {
                                SessionManager(requireContext()).clear()
                                findNavController().navigate(R.id.loginFragment)
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }

    private class ReservationsAdapter : RecyclerView.Adapter<ReservationViewHolder>() {
        private var reservations: List<ReservationResponse> = emptyList()

        fun submitList(items: List<ReservationResponse>) {
            reservations = items
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
            val binding = ItemReservationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ReservationViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
            holder.bind(reservations[position])
        }

        override fun getItemCount(): Int = reservations.size
    }

    private class ReservationViewHolder(private val b: ItemReservationBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(r: ReservationResponse) {
            val amountStr = r.montantTotal?.let {
                String.format(Locale.US, "%.2f %s", it, r.currency ?: "TND")
            } ?: "-"

            b.tvNomOffre.text = r.nomOffre ?: "Offre"
            b.tvStatus.text = r.paymentStatus ?: "CONFIRMEE"
            b.tvDetails.text = "Personnes : ${r.quantite} · Chambres : ${r.nombreChambres ?: 1}" +
                    (r.paymentRef?.let { "\nRéférence : $it" } ?: "")
            b.tvDate.text = r.createdAt.orEmpty()
            b.tvMontant.text = amountStr
        }
    }
}
