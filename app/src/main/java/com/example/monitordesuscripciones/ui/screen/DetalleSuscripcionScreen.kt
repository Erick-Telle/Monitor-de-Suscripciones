package com.example.monitordesuscripciones.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.monitordesuscripciones.ui.MonitorViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSuscripcionScreen(
    viewModel: MonitorViewModel,
    id: String,
    onBack: () -> Unit
) {
    val suscripcion = viewModel.obtenerPorId(id)
    if (suscripcion == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalle") },
                    navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
                Text("Suscripcion no encontrada.")
            }
        }
        return
    }

    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val dias = suscripcion.diasHastaProximoPago()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de suscripcion") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(suscripcion.nombre, style = MaterialTheme.typography.headlineSmall)
            Text("Costo: ${suscripcion.costo.asCurrency()}")
            Text("Ciclo: ${suscripcion.tipoCiclo()}")
            Text("Costo mensual equivalente: ${suscripcion.costoMensualEquivalente().asCurrency()}")
            Text("Fecha de inicio: ${suscripcion.fechaInicio.format(formatter)}")
            Text("Estado: ${if (suscripcion.activa) "Activa" else "Cancelada"}")
            Text("Proximo pago: ${suscripcion.proximoPagoTexto()}")
            Text("Dias restantes: ${dias ?: "No aplica"}")

            Button(
                onClick = {
                    viewModel.cambiarEstado(suscripcion.id, !suscripcion.activa)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (suscripcion.activa) "Cancelar" else "Reactivar")
            }

            Button(
                onClick = {
                    viewModel.eliminar(suscripcion.id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar")
            }
        }
    }
}
