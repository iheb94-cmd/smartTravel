package com.isetr.smarttravel.data.remote

import com.isetr.smarttravel.data.model.ConfirmPaymentRequest
import com.isetr.smarttravel.data.model.CreatePaymentIntentRequest
import com.isetr.smarttravel.data.model.PaymentResponse
import com.isetr.smarttravel.data.model.ReservationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface PaymentApi {

    @POST("payments/create-intent")
    suspend fun createIntent(@Body request: CreatePaymentIntentRequest): Response<PaymentResponse>

    @POST("payments/confirm")
    suspend fun confirmPayment(@Body request: ConfirmPaymentRequest): Response<PaymentResponse>

    @GET("reservations/me")
    suspend fun getMyReservations(): Response<List<ReservationResponse>>
}
interface PaymentApi {
}
