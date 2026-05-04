package com.example.monitordesuscripciones.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GestorSuscripciones(private val recordatorio: Recordatorio) {
    private val _suscripciones = MutableStateFlow<List<Suscripcion>>(emptyList())
    val suscripciones: StateFlow<List<Suscripcion>> = _suscripciones.asStateFlow()

    fun agregar(s: Suscripcion) {
        _suscripciones.value = _suscripciones.value + s
    }

    fun eliminar(s: Suscripcion) {
        _suscripciones.value = _suscripciones.value - s
    }

    fun cancelar(s: Suscripcion) {
        s.activa = false
        _suscripciones.value = _suscripciones.value.map { if (it == s) s else it }
    }

    fun reactivar(s: Suscripcion) {
        s.activa = true
        _suscripciones.value = _suscripciones.value.map { if (it == s) s else it }
    }

    fun gastoMensualTotal(): Double {
        return _suscripciones.value.filter { it.activa }.sumOf { it.costoMensualEquivalente() }
    }

    fun proximosPagos(diasLimite: Long = 7): List<Suscripcion> {
        return _suscripciones.value.filter { s ->
            s.activa && (s.diasHastaProximoPago() ?: Long.MAX_VALUE) <= diasLimite
        }
    }

    fun verificarRecordatorios() {
        proximosPagos(3).forEach { s ->
            recordatorio.notificar("⚠️ ${s.nombre} vence en ${s.diasHastaProximoPago()} días.")
        }
    }
}
