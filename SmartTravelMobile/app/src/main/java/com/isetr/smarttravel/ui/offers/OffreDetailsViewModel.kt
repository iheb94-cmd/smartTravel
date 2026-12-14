package com.isetr.smarttravel.ui.offers

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.Circuit
import com.isetr.smarttravel.data.model.Hotel
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.repository.OffreRepository
import com.isetr.smarttravel.data.remote.RetrofitClient
import com.isetr.smarttravel.ui.auth.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

data class OffreDetails(
    val offre: Offre,
    val hotel: Hotel?,
    val circuit: Circuit?
)

class OffreDetailsViewModel(
    private val repository: OffreRepository = OffreRepository()
) : ViewModel() {
class OffreDetailsViewModel : ViewModel() {

    private val _details = MutableStateFlow<UiState<OffreDetails>>(UiState.Loading)
    val details: StateFlow<UiState<OffreDetails>> = _details

    fun load(id: Int) {
        viewModelScope.launch {
            _details.value = UiState.Loading
            _details.value = try {
                val offre = repository.getOffre(id)
                val api = RetrofitClient.offerApi
                val offre = api.getOffre(id)

                coroutineScope {
                    val hotelDeferred = async {
                        try {
                            repository.getHotel(offre.hotelId)
                        } catch (e: CancellationException) {
                            throw e
                            api.getHotel(offre.hotelId)
                        } catch (e: Exception) {
                            Log.e("DETAILS", "hotel failed: ${e.message}", e)
                            null
                        }
                    }
                    val circuitDeferred = async {
                        try {
                            repository.getCircuit(offre.circuitId)
                        } catch (e: CancellationException) {
                            throw e
                            api.getCircuit(offre.circuitId)
                        } catch (e: Exception) {
                            Log.e("DETAILS", "circuit failed: ${e.message}", e)
                            null
                        }
                    }
                    UiState.Success(
                        OffreDetails(offre, hotelDeferred.await(), circuitDeferred.await())
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("DETAILS", "Network error loading offer details", e)
                UiState.Error("Impossible de joindre le serveur. Vérifiez votre connexion.")
            } catch (e: Exception) {
                Log.e("DETAILS", "offre failed: ${e.message}", e)
                UiState.Error(e.localizedMessage ?: "Impossible de charger les détails")
            }
        }
    }
}
            } catch (e: Exception) {
                Log.e("DETAILS", "offre failed: ${e.message}", e)
                UiState.Error("Impossible de charger les détails")
            }
        }
    }
}
