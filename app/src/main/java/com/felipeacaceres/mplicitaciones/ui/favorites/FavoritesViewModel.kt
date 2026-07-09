package com.felipeacaceres.mplicitaciones.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.FavoritesStore
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesStore: FavoritesStore
) : ViewModel() {

    val favoritos: StateFlow<List<Licitacion>> = favoritesStore.favoritos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun quitar(codigoExterno: String) {
        viewModelScope.launch { favoritesStore.quitar(codigoExterno) }
    }
}
