package com.felipeacaceres.mplicitaciones.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.felipeacaceres.mplicitaciones.util.formatFriendlyDateTime
import com.felipeacaceres.mplicitaciones.util.formatMonto

@Composable
fun DetailScreen(viewModel: DetailViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val esFavorita by viewModel.esFavorita.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when {
            uiState.cargando -> CircularProgressIndicator()
            uiState.error != null -> Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
            uiState.licitacion != null -> {
                val licitacion = uiState.licitacion!!
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        licitacion.Nombre ?: "(Sin nombre)",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.toggleFavorito() }) {
                        Icon(
                            imageVector = if (esFavorita) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Favorito"
                        )
                    }
                }
                Text(licitacion.CodigoExterno, style = MaterialTheme.typography.bodyMedium)
                Divider()

                Fila("Organismo", licitacion.nombreOrganismoEfectivo ?: "-")
                Fila("Estado", licitacion.Estado ?: "-")
                Fila("Tipo", licitacion.Tipo ?: "-")
                Fila("Región", licitacion.Region ?: "-")
                Fila("Fecha de publicación", formatFriendlyDateTime(licitacion.Fechas?.FechaPublicacion ?: licitacion.FechaPublicacion))
                Fila("Fecha de cierre", formatFriendlyDateTime(licitacion.fechaCierreEfectiva))
                Fila("Monto estimado", formatMonto(licitacion.montoEstimadoEfectivo, licitacion.Moneda))
                licitacion.Adjudicacion?.MontoTotalAdjudicacion?.let {
                    Fila("Monto adjudicado", formatMonto(it, licitacion.Moneda))
                }

                if (!licitacion.Descripcion.isNullOrBlank()) {
                    Divider()
                    Text("Descripción", style = MaterialTheme.typography.titleSmall)
                    Text(licitacion.Descripcion)
                }

                val items = licitacion.Items?.Listado.orEmpty()
                if (items.isNotEmpty()) {
                    Divider()
                    Text("Ítems (${items.size})", style = MaterialTheme.typography.titleSmall)
                    items.forEach { item ->
                        Text("• ${item.NombreProducto ?: item.Descripcion ?: "Ítem"} — ${formatMonto(item.MontoUnitarioEstimado, licitacion.Moneda)}")
                    }
                }

                Divider()
                Text(
                    "El portal no permite enlazar directo a la ficha desde el código; " +
                        "copia el código y pégalo en el buscador del portal.",
                    style = MaterialTheme.typography.bodySmall
                )
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                        clipboard.setPrimaryClip(
                            android.content.ClipData.newPlainText("Código licitación", licitacion.CodigoExterno)
                        )
                    }) {
                        Text("Copiar código")
                    }
                    OutlinedButton(onClick = {
                        val url = "https://www.mercadopublico.cl/home/busquedalicitacion"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }) {
                        Text("Abrir buscador del portal")
                    }
                }
            }
        }
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}
