package com.felipeacaceres.mplicitaciones.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Guarda el ticket (API key) de Mercado Público localmente en el dispositivo. */
class TicketPreferences(private val context: Context) {

    private val ticketKey = stringPreferencesKey("mp_ticket")

    val ticket: Flow<String> = context.dataStore.data.map { it[ticketKey] ?: "" }

    suspend fun setTicket(value: String) {
        context.dataStore.edit { it[ticketKey] = value.trim() }
    }
}
