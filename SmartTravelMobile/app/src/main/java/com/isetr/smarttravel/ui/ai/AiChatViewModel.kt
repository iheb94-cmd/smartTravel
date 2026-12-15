
package com.isetr.smarttravel.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

data class AiChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AiChatViewModel : ViewModel() {

    private val repository = AiRepository()

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState

    fun sendMessage(message: String) {

        val question = message.trim()

        if (question.isEmpty() || _uiState.value.isLoading) {
            return
        }

        // Ajouter le message du voyageur
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages +
                    ChatMessage(question, true),
            isLoading = true,
            error = null
        )

        viewModelScope.launch {

            try {

                // Appeler le backend Spring Boot
                val answer = repository.sendMessage(question)

                // Ajouter la réponse de l'IA
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages +
                            ChatMessage(answer, false),
                    isLoading = false
                )

            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Erreur de communication avec l'IA."
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
