package com.felipeacaceres.mplicitaciones.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.TicketPreferences
import com.felipeacaceres.mplicitaciones.data.model.EstadoLicitacion
import com.felipeacaceres.mplicitaciones.data.repository.LicitacionesRepository
import com.felipeacaceres.mplicitaciones.ui.common.ResultadosBusquedaHolder
import com.felipeacaceres.mplicitaciones.util.formatDisplayDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class ModoBusqueda { POR_FECHA, POR_RANGO, POR_CODIGO }

data class SearchUiState(
    val modo: ModoBusqueda = ModoBusqueda.POR_FECHA,
    val fecha: LocalDate = LocalDate.now(),
    val fechaHasta: LocalDate = LocalDate.now(),
    val estado: EstadoLicitacion = EstadoLicitacion.ACTIVAS,
    val codigo: String = "",
    val palabraClave: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val advertencias: List<String> = emptyList()
)

class SearchViewModel(
    private val repository: LicitacionesRepository,
    private val ticketPreferences: TicketPreferences,
    private val resultadosHolder: ResultadosBusquedaHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _navegarAResultados = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val navegarAResultados: SharedFlow<Unit> = _navegarAResultados

    fun onModoChange(modo: ModoBusqueda) { _uiState.value = _uiState.value.copy(modo = modo, error = null) }
    fun onFechaChange(fecha: LocalDate) { _uiState.value = _uiState.value.copy(fecha = fecha) }
    fun onFechaHastaChange(fecha: LocalDate) { _uiState.value = _uiState.value.copy(fechaHasta = fecha) }
    fun onEstadoChange(estado: EstadoLicitacion) { _uiState.value = _uiState.value.copy(estado = estado) }
    fun onCodigoChange(codigo: String) { _uiState.value = _uiState.value.copy(codigo = codigo) }
    fun onPalabraClaveChange(valor: String) { _uiState.value = _uiState.value.copy(palabraClave = valor) }

    fun buscar() {
        val estado = _uiState.value
        viewModelScope.launch {
            _uiState.value = estado.copy(cargando = true, error = null, advertencias = emptyList())
            val ticket = ticketPreferences.ticket.first()
            if (ticket.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    error = "Configura tu ticket de Mercado Público en Ajustes antes de buscar."
                )
                return@launch
            }

            val estadoApi = estado.estado.takeIf { it != EstadoLicitacion.TODOS }?.valorApi

            when (estado.modo) {
                ModoBusqueda.POR_CODIGO -> {
                    if (estado.codigo.isBlank()) {
                        _uiState.value = _uiState.value.copy(cargando = false, error = "Ingresa un código de licitación.")
                        return@launch
                    }
                    repository.buscarPorCodigo(ticket, estado.codigo.trim())
                        .onSuccess { lista ->
                            resultadosHolder.actualizar(lista, "Código ${estado.codigo.trim()}")
                            _uiState.value = _uiState.value.copy(cargando = false)
                            _navegarAResultados.tryEmit(Unit)
                        }
                        .onFailure { manejarError(it) }
                }

                ModoBusqueda.POR_FECHA -> {
                    repository.buscarPorFecha(ticket, estado.fecha, estadoApi)
                        .onSuccess { lista ->
                            val filtradas = filtrarPorPalabraClave(lista, estado.palabraClave)
                            resultadosHolder.actualizar(filtradas, "Licitaciones del ${formatDisplayDate(estado.fecha)}")
                            _uiState.value = _uiState.value.copy(cargando = false)
                            _navegarAResultados.tryEmit(Unit)
                        }
                        .onFailure { manejarError(it) }
                }

                ModoBusqueda.POR_RANGO -> {
                    repository.buscarPorRango(ticket, estado.fecha, estado.fechaHasta, estadoApi)
                        .onSuccess { resultado ->
                            val filtradas = filtrarPorPalabraClave(resultado.licitaciones, estado.palabraClave)
                            resultadosHolder.actualizar(
                                filtradas,
                                "Del ${formatDisplayDate(estado.fecha)} al ${formatDisplayDate(estado.fechaHasta)}"
                            )
                            _uiState.value = _uiState.value.copy(cargando = false, advertencias = resultado.advertencias)
                            _navegarAResultados.tryEmit(Unit)
                        }
                        .onFailure { manejarError(it) }
                }
            }
        }
    }

    private fun filtrarPorPalabraClave(
        lista: List<com.felipeacaceres.mplicitaciones.data.model.Licitacion>,
        palabraClave: String
    ): List<com.felipeacaceres.mplicitaciones.data.model.Licitacion> {
        if (palabraClave.isBlank()) return lista
        val clave = palabraClave.trim()
        return lista.filter {
            it.Nombre?.contains(clave, ignoreCase = true) == true ||
                it.Descripcion?.contains(clave, ignoreCase = true) == true ||
                it.nombreOrganismoEfectivo?.contains(clave, ignoreCase = true) == true
        }
    }

    private fun manejarError(t: Throwable) {
        _uiState.value = _uiState.value.copy(cargando = false, error = t.message ?: "Error desconocido")
    }
}
