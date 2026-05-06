package com.example.monitordesuscripciones.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.monitordesuscripciones.ui.MonitorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(
    viewModel: MonitorViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit
) {
    val suscripciones by viewModel.suscripciones.collectAsState()
    val alertas = suscripciones.filter { it.activa && (it.diasHastaProximoPago() ?: Long.MAX_VALUE) <= 7L }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Proximos pagos") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Volver") } },
                actions = {
                    TextButton(onClick = { viewModel.revisarRecordatorios() }) {
                        Text("Actualizar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        if (alertas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("No hay cobros proximos en los siguientes 7 dias.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alertas, key = { it.id }) { suscripcion ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(suscripcion.nombre)
                            Text("Costo: ${suscripcion.costo.asCurrency()}")
                            Text("Dias restantes: ${suscripcion.diasHastaProximoPago()}")
                        }
                    }
                }
            }
        }
    }
}
