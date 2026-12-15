
package com.isetr.smarttravel.data.repository

import com.isetr.smarttravel.data.model.AiChatRequest
import com.isetr.smarttravel.data.remote.RetrofitClient

class AiRepository {

    suspend fun sendMessage(message: String): String {

        val request = AiChatRequest(message)

        val response = RetrofitClient.aiApi.sendMessage(request)

        return response.answer
    }
}
