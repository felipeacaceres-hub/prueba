package com.felipeacaceres.mplicitaciones.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.felipeacaceres.mplicitaciones.data.local.TicketPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val ticketPreferences: TicketPreferences
) : ViewModel() {

    val ticket: StateFlow<String> = ticketPreferences.ticket
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _guardado = MutableStateFlow(false)
    val guardado: StateFlow<Boolean> = _guardado

    fun guardarTicket(valor: String) {
        viewModelScope.launch {
            ticketPreferences.setTicket(valor)
            _guardado.value = true
        }
    }

    fun limpiarMensajeGuardado() {
        _guardado.value = false
    }
}
