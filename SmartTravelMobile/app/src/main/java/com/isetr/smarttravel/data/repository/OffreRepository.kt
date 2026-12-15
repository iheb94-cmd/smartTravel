package com.isetr.smarttravel.data.repository

import com.isetr.smarttravel.data.model.Circuit
import com.isetr.smarttravel.data.model.Hotel
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.remote.OfferApi
import com.isetr.smarttravel.data.remote.RetrofitClient

class OffreRepository(private val api: OfferApi = RetrofitClient.offerApi) {
    suspend fun getOffres(): List<Offre> {
<<<<<<< HEAD
        return api.getOffres().filter {
            it.statut == "DISPONIBLE"
        }
=======
        return api.getOffres()
>>>>>>> origin/main
    }
    suspend fun getOffre(id: Int): Offre{
        return  api.getOffre(id)
    }
    suspend fun getHotel(id: Int): Hotel {
        return  api.getHotel(id)
    }
    suspend fun getCircuit(id: Int): Circuit {
        return api.getCircuit(id)
    }
<<<<<<< HEAD
=======
    suspend fun getOffres() = api.getOffres()
    suspend fun getOffre(id: Int) = api.getOffre(id)
>>>>>>> origin/main
}
