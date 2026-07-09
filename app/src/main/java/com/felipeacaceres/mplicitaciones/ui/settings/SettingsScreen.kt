package com.felipeacaceres.mplicitaciones.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val ticketGuardado by viewModel.ticket.collectAsState()
    val guardado by viewModel.guardado.collectAsState()
    val context = LocalContext.current

    var texto by remember(ticketGuardado) { mutableStateOf(ticketGuardado) }

    LaunchedEffect(guardado) {
        if (guardado) {
            kotlinx.coroutines.delay(2000)
            viewModel.limpiarMensajeGuardado()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ajustes", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Esta app usa la API pública de Mercado Público, que requiere un " +
                "\"ticket\" (clave de acceso) gratuito asociado a tu RUT.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Ticket de la API") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.guardarTicket(texto) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        if (guardado) {
            Text("Ticket guardado.", color = MaterialTheme.colorScheme.primary)
        }

        OutlinedButton(
            onClick = {
                val url = "https://api.mercadopublico.cl/modules/Participa.aspx"
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Solicitar ticket en api.mercadopublico.cl")
        }

        Text(
            "El formulario está en api.mercadopublico.cl, sección \"Solicitud de Ticket\". " +
                "Completa nombre, RUT y correo; el ticket llega por email y no tiene costo.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
