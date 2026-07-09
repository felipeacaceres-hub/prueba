package com.felipeacaceres.mplicitaciones.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.FavoritesStore
import com.felipeacaceres.mplicitaciones.data.local.TicketPreferences
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.data.repository.LicitacionesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val cargando: Boolean = true,
    val licitacion: Licitacion? = null,
    val error: String? = null
)

class DetailViewModel(
    private val codigo: String,
    private val repository: LicitacionesRepository,
    private val ticketPreferences: TicketPreferences,
    private val favoritesStore: FavoritesStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    val esFavorita: StateFlow<Boolean> = favoritesStore.favoritos
        .map { lista -> lista.any { it.CodigoExterno == codigo } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.value = DetailUiState(cargando = true)
            val ticket = ticketPreferences.ticket.first()
            if (ticket.isBlank()) {
                _uiState.value = DetailUiState(cargando = false, error = "Configura tu ticket en Ajustes.")
                return@launch
            }
            repository.buscarPorCodigo(ticket, codigo)
                .onSuccess { lista ->
                    _uiState.value = DetailUiState(cargando = false, licitacion = lista.firstOrNull())
                }
                .onFailure {
                    _uiState.value = DetailUiState(cargando = false, error = it.message ?: "Error desconocido")
                }
        }
    }

    fun toggleFavorito() {
        val licitacion = _uiState.value.licitacion ?: return
        viewModelScope.launch { favoritesStore.toggle(licitacion) }
    }
}
