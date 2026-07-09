package com.felipeacaceres.mplicitaciones.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.FavoritesStore
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.ui.common.FuenteAnalisis
import com.felipeacaceres.mplicitaciones.ui.common.ResultadosBusquedaHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class Estadisticas(
    val total: Int = 0,
    val montoTotal: Double = 0.0,
    val montoPromedio: Double = 0.0,
    val conMontoInformado: Int = 0,
    val porEstado: List<Pair<String, Int>> = emptyList(),
    val topOrganismos: List<Pair<String, Int>> = emptyList(),
    val porRegion: List<Pair<String, Int>> = emptyList()
)

class AnalysisViewModel(
    private val holder: ResultadosBusquedaHolder,
    private val favoritesStore: FavoritesStore,
    private val fuenteAnalisis: MutableStateFlow<FuenteAnalisis>
) : ViewModel() {

    val fuente: StateFlow<FuenteAnalisis> = fuenteAnalisis

    fun cambiarFuente(fuente: FuenteAnalisis) {
        fuenteAnalisis.value = fuente
    }

    val estadisticas: StateFlow<Estadisticas> = combine(
        fuenteAnalisis,
        holder.resultados,
        favoritesStore.favoritos
    ) { fuente, resultados, favoritos ->
        val dataset = if (fuente == FuenteAnalisis.BUSQUEDA) resultados else favoritos
        calcular(dataset)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Estadisticas())

    private fun calcular(lista: List<Licitacion>): Estadisticas {
        if (lista.isEmpty()) return Estadisticas()

        val montos = lista.mapNotNull { it.montoEstimadoEfectivo }
        val porEstado = lista.groupingBy { it.Estado ?: "Sin estado" }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }

        val porOrganismo = lista.groupingBy { it.nombreOrganismoEfectivo ?: "Sin organismo" }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(5)

        val porRegion = lista.groupingBy { it.Region ?: "Sin región" }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .take(5)

        return Estadisticas(
            total = lista.size,
            montoTotal = montos.sum(),
            montoPromedio = if (montos.isNotEmpty()) montos.sum() / montos.size else 0.0,
            conMontoInformado = montos.size,
            porEstado = porEstado,
            topOrganismos = porOrganismo,
            porRegion = porRegion
        )
    }
}
