package com.example.monitordesuscripciones.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.monitordesuscripciones.domain.Suscripcion
import com.example.monitordesuscripciones.ui.MonitorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSuscripcionesScreen(
    viewModel: MonitorViewModel,
    snackbarHostState: SnackbarHostState,
    onAgregar: () -> Unit,
    onVerAlertas: () -> Unit,
    onDetalle: (String) -> Unit
) {
    val suscripciones by viewModel.suscripciones.collectAsState()
    val gastoMensual by viewModel.gastoMensualTotal.collectAsState()
    var pendienteEliminar by remember { mutableStateOf<Suscripcion?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Suscripciones") },
                actions = {
                    TextButton(onClick = onVerAlertas) { Text("Alertas") }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregar) {
                Text("+")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gasto mensual total", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = gastoMensual.asCurrency(),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (suscripciones.isEmpty()) {
                Text("Aun no tienes suscripciones.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suscripciones, key = { it.id }) { suscripcion ->
                        SuscripcionItem(
                            suscripcion = suscripcion,
                            onDetalle = { onDetalle(suscripcion.id) },
                            onCambiarEstado = { activa ->
                                viewModel.cambiarEstado(suscripcion.id, activa)
                            },
                            onEliminar = {
                                pendienteEliminar = suscripcion
                            }
                        )
                    }
                }
            }
        }
    }

    if (pendienteEliminar != null) {
        AlertDialog(
            onDismissRequest = { pendienteEliminar = null },
            title = { Text("Eliminar suscripcion") },
            text = { Text("Se eliminara ${pendienteEliminar?.nombre}.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.eliminar(pendienteEliminar!!.id)
                    pendienteEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { pendienteEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SuscripcionItem(
    suscripcion: Suscripcion,
    onDetalle: () -> Unit,
    onCambiarEstado: (Boolean) -> Unit,
    onEliminar: () -> Unit
) {
    val dias = suscripcion.diasHastaProximoPago()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetalle() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(suscripcion.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${suscripcion.asResumenCosto()}")
            Text("Proximo pago: ${suscripcion.proximoPagoTexto()}")
            if (dias != null) {
                Text(
                    text = "Faltan $dias dias",
                    color = if (dias <= 3) Color.Red else Color.Unspecified
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (suscripcion.activa) "Activa" else "Cancelada")
                    Switch(
                        checked = suscripcion.activa,
                        onCheckedChange = onCambiarEstado
                    )
                }
                TextButton(onClick = onEliminar) { Text("Eliminar") }
            }
        }
    }
}

private fun Suscripcion.asResumenCosto(): String {
    return "${costo.asCurrency()} - ${tipoCiclo()}"
}
