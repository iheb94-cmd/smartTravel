package com.isetr.smarttravel.data.remote

<<<<<<< HEAD
import com.isetr.smarttravel.data.model.AnnulationPreviewResponse
=======
>>>>>>> origin/main
import com.isetr.smarttravel.data.model.ConfirmPaymentRequest
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.data.model.PaymentResponse
import com.isetr.smarttravel.data.model.ReservationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
<<<<<<< HEAD
import retrofit2.http.Path
=======
>>>>>>> origin/main

interface PaymentApi {

    @POST("payments/create-intent")
    suspend fun createIntent(@Body request: CreatePaymentIntentRequest): Response<PaymentResponse>

    @POST("payments/confirm")
    suspend fun confirmPayment(@Body request: ConfirmPaymentRequest): Response<PaymentResponse>

    @GET("reservations/me")
    suspend fun getMyReservations(): Response<List<ReservationResponse>>
<<<<<<< HEAD

    @GET("reservations/{id}/annulation-preview")
    suspend fun getAnnulationPreview(@Path("id") reservationId: Long): Response<AnnulationPreviewResponse>

    @POST("reservations/{id}/annuler")
    suspend fun annulerReservation(@Path("id") reservationId: Long): Response<ReservationResponse>
=======
}
interface PaymentApi {
>>>>>>> origin/main
}
