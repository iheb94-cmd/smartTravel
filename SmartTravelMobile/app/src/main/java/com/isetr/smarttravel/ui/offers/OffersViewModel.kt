package com.isetr.smarttravel.ui.offers

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.repository.OffreRepository
<<<<<<< HEAD
=======
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttravel.data.model.Offre
import com.isetr.smarttravel.data.remote.RetrofitClient
>>>>>>> origin/main
import com.isetr.smarttravel.ui.auth.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class OffersViewModel(
    private val repository: OffreRepository = OffreRepository()
) : ViewModel() {

<<<<<<< HEAD
=======
class OffersViewModel : ViewModel() {

>>>>>>> origin/main
    private val _offres = MutableStateFlow<UiState<List<Offre>>>(UiState.Loading)
    private val _query = MutableStateFlow("")

    val offres: StateFlow<UiState<List<Offre>>> =
        combine(_offres, _query) { state, query ->
            if (state is UiState.Success && query.isNotBlank()) {
                val q = query.trim().lowercase()
                UiState.Success(state.data.filter { o ->
                    listOf(
                        o.nomOffre,
                        o.nomVol,
                        o.nomHotel,
                        o.nomCircuit,
                        o.dateDebut,
                        o.dateFin,
                        o.nombrePlaces.toString(),
                        o.prixTotal.toString(),
                        o.statut
                    ).any { it?.lowercase()?.contains(q) == true }
                })
            } else state
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)

    init { loadOffres() }

    fun setQuery(q: String) { _query.value = q }

    fun loadOffres() {
        viewModelScope.launch {
            _offres.value = UiState.Loading
            _offres.value = try {
                UiState.Success(repository.getOffres())
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.e("OFFERS_VM", "Network error loading offers", e)
                UiState.Error("Impossible de joindre le serveur. Vérifiez votre connexion.")
            } catch (e: Exception) {
                Log.e("OFFERS_VM", "Error loading offers", e)
                UiState.Error(e.localizedMessage ?: "Impossible de charger les offres")
            }
        }
    }
}
<<<<<<< HEAD
=======
                UiState.Success(RetrofitClient.offerApi.getOffres())
            } catch (e: Exception) {
                UiState.Error("Impossible de charger les offres")
            }
        }
    }
}
>>>>>>> origin/main
