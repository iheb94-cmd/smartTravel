
package com.isetr.smarttravel.data.repository

import com.isetr.smarttravel.data.model.AiRecommendationRequest
import com.isetr.smarttravel.data.model.AiRecommendationResponse
import com.isetr.smarttravel.data.remote.RetrofitClient

class AiRecommendationRepository {

    suspend fun getRecommendations(
        request: AiRecommendationRequest
    ): List<AiRecommendationResponse> {

        val response = RetrofitClient.aiRecommendationApi
            .getRecommendations(request)

        if (response.isSuccessful) {
            return response.body() ?: emptyList()
        } else {
            throw Exception(
                "Erreur serveur : ${response.code()} - ${response.message()}"
            )
        }
    }
}
