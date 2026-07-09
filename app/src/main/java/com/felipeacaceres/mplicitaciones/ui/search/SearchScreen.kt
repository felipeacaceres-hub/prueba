package com.felipeacaceres.mplicitaciones.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.felipeacaceres.mplicitaciones.data.model.EstadoLicitacion
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onIrAResultados: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.navegarAResultados.collect { onIrAResultados() }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Buscar licitaciones", style = MaterialTheme.typography.headlineSmall)

        SelectorModoBusqueda(uiState.modo, viewModel::onModoChange)

        when (uiState.modo) {
            ModoBusqueda.POR_CODIGO -> {
                OutlinedTextField(
                    value = uiState.codigo,
                    onValueChange = viewModel::onCodigoChange,
                    label = { Text("Código de licitación (ej: 1057-4-L124)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            ModoBusqueda.POR_FECHA -> {
                SelectorFecha("Fecha", uiState.fecha, viewModel::onFechaChange)
                SelectorEstado(uiState.estado, viewModel::onEstadoChange)
                OutlinedTextField(
                    value = uiState.palabraClave,
                    onValueChange = viewModel::onPalabraClaveChange,
                    label = { Text("Filtrar por palabra clave (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            ModoBusqueda.POR_RANGO -> {
                SelectorFecha("Desde", uiState.fecha, viewModel::onFechaChange)
                SelectorFecha("Hasta", uiState.fechaHasta, viewModel::onFechaHastaChange)
                SelectorEstado(uiState.estado, viewModel::onEstadoChange)
                OutlinedTextField(
                    value = uiState.palabraClave,
                    onValueChange = viewModel::onPalabraClaveChange,
                    label = { Text("Filtrar por palabra clave (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Se consulta día por día (máx. 31 días), útil para analizar un período.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (uiState.error != null) {
            Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
        }

        if (uiState.advertencias.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Algunos días no se pudieron consultar:", style = MaterialTheme.typography.labelLarge)
                    uiState.advertencias.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
            }
        }

        Button(
            onClick = { viewModel.buscar() },
            enabled = !uiState.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.cargando) "Buscando..." else "Buscar")
        }

        if (uiState.cargando) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun SelectorModoBusqueda(modo: ModoBusqueda, onChange: (ModoBusqueda) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = modo == ModoBusqueda.POR_FECHA,
            onClick = { onChange(ModoBusqueda.POR_FECHA) },
            label = { Text("Por fecha") }
        )
        FilterChip(
            selected = modo == ModoBusqueda.POR_RANGO,
            onClick = { onChange(ModoBusqueda.POR_RANGO) },
            label = { Text("Por rango") }
        )
        FilterChip(
            selected = modo == ModoBusqueda.POR_CODIGO,
            onClick = { onChange(ModoBusqueda.POR_CODIGO) },
            label = { Text("Por código") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFecha(etiqueta: String, fecha: LocalDate, onChange: (LocalDate) -> Unit) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = com.felipeacaceres.mplicitaciones.util.formatDisplayDate(fecha),
        onValueChange = {},
        readOnly = true,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            TextButton(onClick = { mostrarDialogo = true }) { Text("Elegir") }
        }
    )

    if (mostrarDialogo) {
        val estadoPicker = rememberDatePickerState(
            initialSelectedDateMillis = fecha.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarDialogo = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoPicker.selectedDateMillis?.let { millis ->
                        val nuevaFecha = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        onChange(nuevaFecha)
                    }
                    mostrarDialogo = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = estadoPicker)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorEstado(estado: EstadoLicitacion, onChange: (EstadoLicitacion) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
        OutlinedTextField(
            value = estado.etiqueta,
            onValueChange = {},
            readOnly = true,
            label = { Text("Estado") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            EstadoLicitacion.values().forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.etiqueta) },
                    onClick = {
                        onChange(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
