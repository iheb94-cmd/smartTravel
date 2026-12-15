package com.isetr.smarttravel.data.repository

import com.isetr.smarttravel.data.model.Circuit
import com.isetr.smarttravel.data.model.Hotel
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.remote.OfferApi
import com.isetr.smarttravel.data.remote.RetrofitClient

class OffreRepository(private val api: OfferApi = RetrofitClient.offerApi) {
    suspend fun getOffres(): List<Offre> = api.getOffres()
    suspend fun getOffre(id: Int): Offre = api.getOffre(id)
    suspend fun getHotel(id: Int): Hotel = api.getHotel(id)
    suspend fun getCircuit(id: Int): Circuit = api.getCircuit(id)
}
