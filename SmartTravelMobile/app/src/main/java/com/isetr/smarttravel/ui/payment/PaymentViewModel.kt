
package com.isetr.smarttravel.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.AnnulationPreviewResponse
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.data.model.PaymentResponse
import com.isetr.smarttravel.data.model.ReservationResponse
import com.isetr.smarttravel.data.repository.AuthResult
import com.isetr.smarttravel.data.repository.PaymentRepository
import com.isetr.smarttravel.ui.auth.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val repository: PaymentRepository = PaymentRepository()
) : ViewModel() {

    private val _intentState =
        MutableStateFlow<UiState<PaymentResponse>>(UiState.Idle)
    val intentState: StateFlow<UiState<PaymentResponse>> = _intentState

    private val _paymentState =
        MutableStateFlow<UiState<PaymentResponse>>(UiState.Idle)
    val paymentState: StateFlow<UiState<PaymentResponse>> = _paymentState

    private val _reservationsState =
        MutableStateFlow<UiState<List<ReservationResponse>>>(UiState.Idle)
    val reservationsState: StateFlow<UiState<List<ReservationResponse>>> =
        _reservationsState

    private val _cancelPreviewState =
        MutableStateFlow<UiState<AnnulationPreviewResponse>>(UiState.Idle)
    val cancelPreviewState: StateFlow<UiState<AnnulationPreviewResponse>> =
        _cancelPreviewState

    private val _cancelState =
        MutableStateFlow<UiState<ReservationResponse>>(UiState.Idle)
    val cancelState: StateFlow<UiState<ReservationResponse>> = _cancelState

    private var intentJob: Job? = null
    private var confirmJob: Job? = null
    private var resJob: Job? = null
    private var cancelPreviewJob: Job? = null
    private var cancelJob: Job? = null

    fun createIntent(request: CreatePaymentIntentRequest) {
        if (_intentState.value is UiState.Loading) return

        _intentState.value = UiState.Loading
        intentJob = viewModelScope.launch {
            _intentState.value = try {
                when (val r = repository.createIntent(request)) {
                    is AuthResult.Success -> UiState.Success(r.data)
                    is AuthResult.Error -> UiState.Error(r.message)
                }
            } catch (e: Exception) {
                UiState.Error(
                    e.localizedMessage ?: "Erreur d'initialisation du paiement"
                )
            }
        }
    }

    fun confirmPayment(paymentIntentId: String) {
        if (_paymentState.value is UiState.Loading) return

        _paymentState.value = UiState.Loading
        confirmJob = viewModelScope.launch {
            _paymentState.value = try {
                when (val r = repository.confirmPayment(paymentIntentId)) {
                    is AuthResult.Success -> UiState.Success(r.data)
                    is AuthResult.Error -> UiState.Error(r.message)
                }
            } catch (e: Exception) {
                UiState.Error(
                    e.localizedMessage ?: "Erreur de confirmation du paiement"
                )
            }
        }
    }

    fun loadMyReservations() {
        resJob?.cancel()
        _reservationsState.value = UiState.Loading

        resJob = viewModelScope.launch {
            _reservationsState.value = try {
                when (val r = repository.getMyReservations()) {
                    is AuthResult.Success -> UiState.Success(r.data)
                    is AuthResult.Error -> UiState.Error(r.message)
                }
            } catch (e: Exception) {
                UiState.Error(
                    e.localizedMessage ?: "Erreur lors du chargement des réservations"
                )
            }
        }
    }

    fun getAnnulationPreview(reservationId: Long) {
        cancelPreviewJob?.cancel()
        _cancelPreviewState.value = UiState.Loading

        cancelPreviewJob = viewModelScope.launch {
            _cancelPreviewState.value = try {
                when (val r = repository.getAnnulationPreview(reservationId)) {
                    is AuthResult.Success -> UiState.Success(r.data)
                    is AuthResult.Error -> UiState.Error(r.message)
                }
            } catch (e: Exception) {
                UiState.Error(
                    e.localizedMessage ?: "Erreur lors du calcul des frais d'annulation"
                )
            }
        }
    }

    fun annulerReservation(reservationId: Long) {
        cancelJob?.cancel()
        _cancelState.value = UiState.Loading

        cancelJob = viewModelScope.launch {
            _cancelState.value = try {
                when (val r = repository.annulerReservation(reservationId)) {
                    is AuthResult.Success -> UiState.Success(r.data)
                    is AuthResult.Error -> UiState.Error(r.message)
                }
            } catch (e: Exception) {
                UiState.Error(
                    e.localizedMessage ?: "Erreur lors de l'annulation de la réservation"
                )
            }
        }
    }

    fun resetCancelState() {
        _cancelPreviewState.value = UiState.Idle
        _cancelState.value = UiState.Idle
    }

    fun resetPaymentState() {
        _intentState.value = UiState.Idle
        _paymentState.value = UiState.Idle
    }
}
