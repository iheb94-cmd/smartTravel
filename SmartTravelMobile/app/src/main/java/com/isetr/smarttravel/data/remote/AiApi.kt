
package com.isetr.smarttravel.data.remote

import com.isetr.smarttravel.data.model.AiChatRequest
import com.isetr.smarttravel.data.model.AiChatResponse

import retrofit2.http.Body
import retrofit2.http.POST

interface AiApi {

    @POST("api/ai/chat")
    suspend fun sendMessage(
        @Body request: AiChatRequest
    ): AiChatResponse
}
