package com.felipeacaceres.mplicitaciones.ui.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.felipeacaceres.mplicitaciones.ui.common.FuenteAnalisis
import com.felipeacaceres.mplicitaciones.util.formatMonto

@Composable
fun AnalysisScreen(viewModel: AnalysisViewModel) {
    val fuente by viewModel.fuente.collectAsState()
    val estadisticas by viewModel.estadisticas.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Análisis de licitaciones", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = fuente == FuenteAnalisis.BUSQUEDA,
                onClick = { viewModel.cambiarFuente(FuenteAnalisis.BUSQUEDA) },
                label = { Text("Última búsqueda") }
            )
            FilterChip(
                selected = fuente == FuenteAnalisis.FAVORITOS,
                onClick = { viewModel.cambiarFuente(FuenteAnalisis.FAVORITOS) },
                label = { Text("Favoritos") }
            )
        }

        if (estadisticas.total == 0) {
            Text("No hay datos para analizar todavía. Realiza una búsqueda o guarda favoritos.")
            return@Column
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Resumen", style = MaterialTheme.typography.titleMedium)
                Text("Total de licitaciones: ${estadisticas.total}")
                Text("Monto total estimado: ${formatMonto(estadisticas.montoTotal)}")
                Text("Monto promedio: ${formatMonto(estadisticas.montoPromedio)}")
                Text("Con monto informado: ${estadisticas.conMontoInformado} de ${estadisticas.total}")
            }
        }

        SeccionBarras("Por estado", estadisticas.porEstado)
        SeccionBarras("Top organismos compradores", estadisticas.topOrganismos)
        SeccionBarras("Por región", estadisticas.porRegion)
    }
}

@Composable
private fun SeccionBarras(titulo: String, datos: List<Pair<String, Int>>) {
    if (datos.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Divider()
            val maximo = datos.maxOf { it.second }.coerceAtLeast(1)
            datos.forEach { (etiqueta, valor) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("$etiqueta ($valor)", style = MaterialTheme.typography.bodySmall)
                    BarraProporcional(fraccion = valor.toFloat() / maximo)
                }
            }
        }
    }
}

@Composable
private fun BarraProporcional(fraccion: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
        val alturaFondo = size.height
        drawRect(color = Color(0xFFE0E0E0), size = size)
        drawRect(
            color = Color(0xFF0B3D91),
            size = androidx.compose.ui.geometry.Size(size.width * fraccion.coerceIn(0f, 1f), alturaFondo)
        )
    }
}
