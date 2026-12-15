
package com.isetr.smarttravel.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.AiRecommendationRequest
import com.isetr.smarttravel.data.model.AiRecommendationResponse
import com.isetr.smarttravel.data.repository.AiRecommendationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AiRecommendationUiState(
    val isLoading: Boolean = false,
    val recommendations: List<AiRecommendationResponse> = emptyList(),
    val error: String? = null
)

class AiRecommendationViewModel : ViewModel() {

    private val repository = AiRecommendationRepository()

    private val _uiState = MutableStateFlow(AiRecommendationUiState())
    val uiState: StateFlow<AiRecommendationUiState> = _uiState.asStateFlow()

    fun getRecommendations(request: AiRecommendationRequest) {

        viewModelScope.launch {

            _uiState.value = AiRecommendationUiState(
                isLoading = true
            )

            try {
                val results = repository.getRecommendations(request)

                _uiState.value = AiRecommendationUiState(
                    isLoading = false,
                    recommendations = results
                )

            } catch (e: Exception) {

                _uiState.value = AiRecommendationUiState(
                    isLoading = false,
                    error = e.message ?: "Une erreur est survenue."
                )
            }
        }
    }
}
