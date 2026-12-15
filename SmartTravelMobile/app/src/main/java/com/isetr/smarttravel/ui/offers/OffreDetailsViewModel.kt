package com.isetr.smarttravel.ui.offers

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.Circuit
import com.isetr.smarttravel.data.model.Hotel
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.repository.OffreRepository
<<<<<<< HEAD
=======
import com.isetr.smarttravel.data.remote.RetrofitClient
>>>>>>> origin/main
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
<<<<<<< HEAD
=======
class OffreDetailsViewModel : ViewModel() {
>>>>>>> origin/main

    private val _details = MutableStateFlow<UiState<OffreDetails>>(UiState.Loading)
    val details: StateFlow<UiState<OffreDetails>> = _details

    fun load(id: Int) {
        viewModelScope.launch {
            _details.value = UiState.Loading
            _details.value = try {
                val offre = repository.getOffre(id)
<<<<<<< HEAD
=======
                val api = RetrofitClient.offerApi
                val offre = api.getOffre(id)
>>>>>>> origin/main

                coroutineScope {
                    val hotelDeferred = async {
                        try {
                            repository.getHotel(offre.hotelId)
                        } catch (e: CancellationException) {
                            throw e
<<<<<<< HEAD
=======
                            api.getHotel(offre.hotelId)
>>>>>>> origin/main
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
<<<<<<< HEAD
=======
                            api.getCircuit(offre.circuitId)
>>>>>>> origin/main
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
<<<<<<< HEAD
=======
            } catch (e: Exception) {
                Log.e("DETAILS", "offre failed: ${e.message}", e)
                UiState.Error("Impossible de charger les détails")
            }
        }
    }
}
>>>>>>> origin/main
