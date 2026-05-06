package com.example.monitordesuscripciones.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.monitordesuscripciones.ui.MonitorViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class TipoSuscripcion { Mensual, Anual, Personalizada }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarSuscripcionScreen(
    viewModel: MonitorViewModel,
    onBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var costo by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf(TipoSuscripcion.Mensual) }
    var diaMes by remember { mutableStateOf("1") }
    var diasCiclo by remember { mutableStateOf("45") }
    var fechaInicio by remember { mutableStateOf(LocalDate.now()) }
    var mostrarCalendario by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva suscripcion") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = costo,
                onValueChange = { costo = it },
                label = { Text("Costo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoSuscripcion.entries.forEach { opcion ->
                    FilterChip(
                        selected = tipo == opcion,
                        onClick = { tipo = opcion },
                        label = { Text(opcion.name) }
                    )
                }
            }

            when (tipo) {
                TipoSuscripcion.Mensual -> {
                    OutlinedTextField(
                        value = diaMes,
                        onValueChange = { diaMes = it },
                        label = { Text("Dia del mes (1-28)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TipoSuscripcion.Personalizada -> {
                    OutlinedTextField(
                        value = diasCiclo,
                        onValueChange = { diasCiclo = it },
                        label = { Text("Dias del ciclo") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TipoSuscripcion.Anual -> Unit
            }

            Text("Inicio: ${fechaInicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
            Button(onClick = { mostrarCalendario = true }) {
                Text("Seleccionar fecha")
            }

            if (error != null) {
                Text(error!!)
            }

            Button(
                onClick = {
                    val nombreLimpio = nombre.trim()
                    val costoDouble = costo.toDoubleOrNull()
                    if (nombreLimpio.isBlank() || costoDouble == null || costoDouble <= 0.0) {
                        error = "Completa nombre y costo valido."
                        return@Button
                    }

                    when (tipo) {
                        TipoSuscripcion.Mensual -> {
                            val dia = diaMes.toIntOrNull()
                            if (dia == null || dia !in 1..28) {
                                error = "El dia mensual debe estar entre 1 y 28."
                                return@Button
                            }
                            viewModel.agregarMensual(nombreLimpio, costoDouble, fechaInicio, dia)
                        }
                        TipoSuscripcion.Anual -> {
                            viewModel.agregarAnual(nombreLimpio, costoDouble, fechaInicio)
                        }
                        TipoSuscripcion.Personalizada -> {
                            val ciclo = diasCiclo.toLongOrNull()
                            if (ciclo == null || ciclo <= 0L) {
                                error = "Ingresa dias del ciclo mayores a 0."
                                return@Button
                            }
                            viewModel.agregarPersonalizada(nombreLimpio, costoDouble, fechaInicio, ciclo)
                        }
                    }
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }

    if (mostrarCalendario) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = fechaInicio.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                Button(onClick = {
                    val selected = pickerState.selectedDateMillis
                    if (selected != null) {
                        fechaInicio = Instant.ofEpochMilli(selected)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    mostrarCalendario = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
