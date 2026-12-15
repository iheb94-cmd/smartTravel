
package com.isetr.smarttravel.data.model

import com.google.gson.annotations.SerializedName

data class AiRecommendationRequest(
    @SerializedName("budgetMax")
    val budgetMax: Double,

    @SerializedName("destination")
    val destination: String,

    @SerializedName("typeCircuit")
    val typeCircuit: String,

    @SerializedName("nombreVoyageurs")
    val nombreVoyageurs: Int
)

data class AiRecommendationResponse(
    @SerializedName("idOffre")
    val idOffre: Long,

    @SerializedName("nomOffre")
    val nomOffre: String,

    @SerializedName("destination")
    val destination: String?,

    @SerializedName("nomVol")
    val nomVol: String?,

    @SerializedName("nomHotel")
    val nomHotel: String?,

    @SerializedName("nomCircuit")
    val nomCircuit: String?,

    @SerializedName("prixTotal")
    val prixTotal: Double,

    @SerializedName("dateDebut")
    val dateDebut: String?,

    @SerializedName("dateFin")
    val dateFin: String?,

    @SerializedName("nombrePlaces")
    val nombrePlaces: Int,

    @SerializedName("raisonRecommandation")
    val raisonRecommandation: String
)
