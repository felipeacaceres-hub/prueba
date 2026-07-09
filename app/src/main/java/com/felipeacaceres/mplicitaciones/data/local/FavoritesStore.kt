package com.felipeacaceres.mplicitaciones.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")

/**
 * Persiste licitaciones guardadas como favoritas (para análisis posterior)
 * usando DataStore con una lista serializada en JSON, evitando la necesidad
 * de Room y su procesador de anotaciones.
 */
class FavoritesStore(private val context: Context) {

    private val favoritesKey = stringPreferencesKey("favorites_json")
    private val json = Json { ignoreUnknownKeys = true }

    val favoritos: Flow<List<Licitacion>> = context.favoritesDataStore.data.map { prefs ->
        val raw = prefs[favoritesKey] ?: return@map emptyList()
        runCatching {
            json.decodeFromString<List<Licitacion>>(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun toggle(licitacion: Licitacion) {
        context.favoritesDataStore.edit { prefs ->
            val current = prefs[favoritesKey]?.let {
                runCatching { json.decodeFromString<List<Licitacion>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()

            val yaExiste = current.any { it.CodigoExterno == licitacion.CodigoExterno }
            val actualizado = if (yaExiste) {
                current.filterNot { it.CodigoExterno == licitacion.CodigoExterno }
            } else {
                current + licitacion
            }
            prefs[favoritesKey] = json.encodeToString(actualizado)
        }
    }

    suspend fun quitar(codigoExterno: String) {
        context.favoritesDataStore.edit { prefs ->
            val current = prefs[favoritesKey]?.let {
                runCatching { json.decodeFromString<List<Licitacion>>(it) }.getOrDefault(emptyList())
            } ?: emptyList()
            prefs[favoritesKey] = json.encodeToString(current.filterNot { it.CodigoExterno == codigoExterno })
        }
    }
}
