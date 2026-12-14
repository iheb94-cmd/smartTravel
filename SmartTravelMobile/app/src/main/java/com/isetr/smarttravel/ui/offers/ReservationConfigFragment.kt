package com.isetr.smarttravel.ui.offers

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.isetr.smarttravel.R
import com.isetr.smarttravel.data.local.SessionManager
import com.isetr.smarttravel.databinding.FragmentReservationConfigBinding
import java.util.Locale

class ReservationConfigFragment : Fragment(R.layout.fragment_reservation_config) {

    private val offreId by lazy { requireArguments().getInt("offreId") }
    private val nomOffre by lazy { requireArguments().getString("nomOffre").orEmpty() }
    private val prixTotalUnit by lazy { requireArguments().getDouble("prixTotal", 0.0) }
    private val nombrePlacesMax by lazy { requireArguments().getInt("nombrePlaces", 1) }
    private val hasHotel by lazy { requireArguments().getBoolean("hasHotel", true) }

    private var quantite = 1
    private var nombreChambres = 1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val b = FragmentReservationConfigBinding.bind(view)

        b.btnBack.setOnClickListener { findNavController().popBackStack() }
        b.tvNomOffre.text = nomOffre
        b.tvPrixUnitaire.text = String.format(Locale.US, "Prix unitaire : %.2f TND", prixTotalUnit)

        val maxPlaces = maxOf(1, nombrePlacesMax)
        b.tvMaxPersons.text = "Places disponibles : $maxPlaces"

        b.cardRooms.isVisible = hasHotel

        updateCountersAndTotal(b, maxPlaces)

        b.btnMinPersons.setOnClickListener {
            if (quantite > 1) {
                quantite--
                updateCountersAndTotal(b, maxPlaces)
            }
        }
        b.btnPlusPersons.setOnClickListener {
            if (quantite < maxPlaces) {
                quantite++
                updateCountersAndTotal(b, maxPlaces)
            } else {
                Toast.makeText(requireContext(), "Nombre maximum de places atteint", Toast.LENGTH_SHORT).show()
            }
        }

        b.btnMinRooms.setOnClickListener {
            if (nombreChambres > 1) {
                nombreChambres--
                updateCountersAndTotal(b, maxPlaces)
            }
        }
        b.btnPlusRooms.setOnClickListener {
            nombreChambres++
            updateCountersAndTotal(b, maxPlaces)
        }

        b.btnProceedPayment.setOnClickListener {
            if (!SessionManager(requireContext()).isLoggedIn()) {
                Toast.makeText(requireContext(), "Connectez-vous pour réserver", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.loginFragment)
            } else {
                val remarque = b.etRemarque.text?.toString()?.trim().orEmpty()
                val totalAmount = prixTotalUnit * quantite

                val args = Bundle().apply {
                    putInt("offreId", offreId)
                    putString("nomOffre", nomOffre)
                    putInt("quantite", quantite)
                    putInt("nombreChambres", if (hasHotel) nombreChambres else 1)
                    putDouble("montantTotal", totalAmount)
                    putString("remarque", remarque)
                }
                findNavController().navigate(R.id.paiementCarteFragment, args)
            }
        }
    }

    private fun updateCountersAndTotal(b: FragmentReservationConfigBinding, maxPlaces: Int) {
        b.tvPersonsCount.text = quantite.toString()
        b.tvRoomsCount.text = nombreChambres.toString()

        b.btnMinPersons.isEnabled = quantite > 1
        b.btnPlusPersons.isEnabled = quantite < maxPlaces

        b.btnMinRooms.isEnabled = nombreChambres > 1

        val total = prixTotalUnit * quantite
        b.tvMontantTotal.text = String.format(Locale.US, "%.2f TND", total)
    }
}
