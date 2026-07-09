package com.felipeacaceres.mplicitaciones.ui.results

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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.util.formatFriendlyDateTime
import com.felipeacaceres.mplicitaciones.util.formatMonto

@Composable
fun ResultsScreen(
    viewModel: ResultsViewModel,
    onAbrirDetalle: (String) -> Unit
) {
    val resultados by viewModel.resultados.collectAsState()
    val etiqueta by viewModel.etiqueta.collectAsState()
    val favoritos by viewModel.codigosFavoritos.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.titleMedium)
        Text(
            "${resultados.size} licitación(es) encontradas",
            style = MaterialTheme.typography.bodyMedium
        )

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(4.dp))

        if (resultados.isEmpty()) {
            Text("No hay resultados para mostrar. Intenta con otros parámetros de búsqueda.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(resultados, key = { it.CodigoExterno }) { licitacion ->
                    TarjetaLicitacion(
                        licitacion = licitacion,
                        esFavorita = favoritos.contains(licitacion.CodigoExterno),
                        onClick = { onAbrirDetalle(licitacion.CodigoExterno) },
                        onToggleFavorito = { viewModel.toggleFavorito(licitacion) }
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaLicitacion(
    licitacion: Licitacion,
    esFavorita: Boolean,
    onClick: () -> Unit,
    onToggleFavorito: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    licitacion.Nombre ?: "(Sin nombre)",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(licitacion.CodigoExterno, style = MaterialTheme.typography.bodySmall)
                licitacion.nombreOrganismoEfectivo?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Estado: ${licitacion.Estado ?: "-"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Cierre: ${formatFriendlyDateTime(licitacion.fechaCierreEfectiva)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Monto: ${formatMonto(licitacion.montoEstimadoEfectivo, licitacion.Moneda)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onToggleFavorito) {
                Icon(
                    imageVector = if (esFavorita) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = "Favorito"
                )
            }
        }
    }
}
