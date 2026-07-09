package com.felipeacaceres.mplicitaciones.ui.common

import android.content.Context
import com.felipeacaceres.mplicitaciones.data.local.FavoritesStore
import com.felipeacaceres.mplicitaciones.data.local.TicketPreferences
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.data.repository.LicitacionesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class FuenteAnalisis { BUSQUEDA, FAVORITOS }

/** Contenedor manual de dependencias (sin Hilt/Dagger) para mantener el build simple. */
class AppContainer(context: Context) {
    val repository = LicitacionesRepository()
    val ticketPreferences = TicketPreferences(context.applicationContext)
    val favoritesStore = FavoritesStore(context.applicationContext)
    val resultadosCompartidos = ResultadosBusquedaHolder()
    val fuenteAnalisis = MutableStateFlow(FuenteAnalisis.BUSQUEDA)
}

/**
 * Mantiene en memoria los resultados de la última búsqueda para que la
 * pantalla de Análisis pueda operar sobre el mismo conjunto sin repetir
 * llamadas a la red.
 */
class ResultadosBusquedaHolder {
    private val _resultados = MutableStateFlow<List<Licitacion>>(emptyList())
    val resultados: StateFlow<List<Licitacion>> = _resultados.asStateFlow()

    private val _etiqueta = MutableStateFlow("")
    val etiqueta: StateFlow<String> = _etiqueta.asStateFlow()

    fun actualizar(licitaciones: List<Licitacion>, etiqueta: String) {
        _resultados.value = licitaciones
        _etiqueta.value = etiqueta
    }
}
