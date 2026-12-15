package com.isetr.smarttravel.data.repository

import android.util.Log
import com.google.gson.Gson
import com.isetr.smarttravel.data.model.AnnulationPreviewResponse
import com.isetr.smarttravel.data.model.ConfirmPaymentRequest
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.data.model.ErrorResponse
import com.isetr.smarttravel.data.model.PaymentResponse
import com.isetr.smarttravel.data.model.ReservationResponse
import com.isetr.smarttravel.data.remote.PaymentApi
import com.isetr.smarttravel.data.remote.RetrofitClient
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class PaymentRepository(
    private val api: PaymentApi = RetrofitClient.paymentApi
) {

    suspend fun createIntent(
        request: CreatePaymentIntentRequest
    ): AuthResult<PaymentResponse> =
        safeCall("Impossible d'initialiser le paiement") {
            api.createIntent(request)
        }

    suspend fun confirmPayment(
        paymentIntentId: String
    ): AuthResult<PaymentResponse> =
        safeCall("Impossible de confirmer le paiement") {
            api.confirmPayment(ConfirmPaymentRequest(paymentIntentId))
        }

    suspend fun getMyReservations(): AuthResult<List<ReservationResponse>> =
        safeCall("Impossible de récupérer vos réservations") {
            api.getMyReservations()
        }

    suspend fun getAnnulationPreview(
        reservationId: Long
    ): AuthResult<AnnulationPreviewResponse> =
        safeCall("Impossible d'obtenir l'aperçu de l'annulation") {
            api.getAnnulationPreview(reservationId)
        }

    suspend fun annulerReservation(
        reservationId: Long
    ): AuthResult<ReservationResponse> =
        safeCall("Impossible d'annuler la réservation") {
            api.annulerReservation(reservationId)
        }

    private suspend fun <T> safeCall(
        defaultError: String,
        call: suspend () -> Response<T>
    ): AuthResult<T> {
        return try {
            val response = call()

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    AuthResult.Success(body)
                } else {
                    AuthResult.Error("Réponse vide du serveur")
                }
            } else if (response.code() == 401) {
                AuthResult.Error(
                    "Session expirée. Veuillez vous reconnecter."
                )
            } else {
                Log.e(
                    "PAYMENT",
                    "HTTP ${response.code()} for ${response.raw().request.url}: ${response.message()}"
                )
                AuthResult.Error(parseError(response) ?: defaultError)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            AuthResult.Error(
                "Impossible de joindre le serveur. Vérifiez votre connexion."
            )
        } catch (e: Exception) {
            Log.e("PAYMENT", "Unexpected error", e)
            AuthResult.Error("Une erreur inattendue est survenue")
        }
    }

    private fun <T> parseError(response: Response<T>): String? =
        try {
            val json = response.errorBody()?.string()

            if (json.isNullOrBlank()) {
                null
            } else {
                val parsedMessage =
                    Gson().fromJson(json, ErrorResponse::class.java)?.message

                parsedMessage ?: try {
                    val map = Gson().fromJson(json, Map::class.java)
                    (map["error"] ?: map["message"] ?: map["detail"])?.toString()
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
}