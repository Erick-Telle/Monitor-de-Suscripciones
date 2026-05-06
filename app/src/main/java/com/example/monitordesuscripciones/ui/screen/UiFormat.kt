package com.example.monitordesuscripciones.ui.screen

import com.example.monitordesuscripciones.domain.Suscripcion
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun Double.asCurrency(): String = currencyFormat.format(this)

fun Suscripcion.proximoPagoTexto(): String {
    return calcularProximoPago()?.format(dateFormat) ?: "Sin pago programado"
}
