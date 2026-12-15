
package com.isetr.smarttravel.data.remote

import com.isetr.smarttravel.data.model.AiRecommendationRequest
import com.isetr.smarttravel.data.model.AiRecommendationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AiRecommendationApi {

    @POST("api/ai/recommendations")
    suspend fun getRecommendations(
        @Body request: AiRecommendationRequest
    ): Response<List<AiRecommendationResponse>>
}
