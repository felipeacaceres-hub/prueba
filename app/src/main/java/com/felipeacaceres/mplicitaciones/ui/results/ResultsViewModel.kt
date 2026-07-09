package com.felipeacaceres.mplicitaciones.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.FavoritesStore
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.ui.common.ResultadosBusquedaHolder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResultsViewModel(
    private val holder: ResultadosBusquedaHolder,
    private val favoritesStore: FavoritesStore
) : ViewModel() {

    val resultados: StateFlow<List<Licitacion>> = holder.resultados
    val etiqueta: StateFlow<String> = holder.etiqueta

    val codigosFavoritos: StateFlow<Set<String>> = favoritesStore.favoritos
        .map { lista -> lista.map { it.CodigoExterno }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun toggleFavorito(licitacion: Licitacion) {
        viewModelScope.launch { favoritesStore.toggle(licitacion) }
    }
}
