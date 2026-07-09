package com.felipeacaceres.mplicitaciones.ui.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.felipeacaceres.mplicitaciones.util.formatFriendlyDateTime
import com.felipeacaceres.mplicitaciones.util.formatMonto

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onAbrirDetalle: (String) -> Unit
) {
    val favoritos by viewModel.favoritos.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Licitaciones favoritas", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Guarda licitaciones para comparar y analizarlas más tarde, sin depender de una búsqueda activa.",
            style = MaterialTheme.typography.bodySmall
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(4.dp))

        if (favoritos.isEmpty()) {
            Text("Aún no has guardado licitaciones. Toca la estrella en un resultado o detalle para agregarla aquí.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(favoritos, key = { it.CodigoExterno }) { licitacion ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAbrirDetalle(licitacion.CodigoExterno) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(licitacion.Nombre ?: "(Sin nombre)", style = MaterialTheme.typography.titleSmall)
                                Text(licitacion.CodigoExterno, style = MaterialTheme.typography.bodySmall)
                                licitacion.nombreOrganismoEfectivo?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    "Cierre: ${formatFriendlyDateTime(licitacion.fechaCierreEfectiva)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Monto: ${formatMonto(licitacion.montoEstimadoEfectivo, licitacion.Moneda)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { viewModel.quitar(licitacion.CodigoExterno) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Quitar de favoritos")
                            }
                        }
                    }
                }
            }
        }
    }
}
