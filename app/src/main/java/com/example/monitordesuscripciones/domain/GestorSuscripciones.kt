package com.example.monitordesuscripciones.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GestorSuscripciones(private val recordatorio: Recordatorio) {
    private val _suscripciones = MutableStateFlow<List<Suscripcion>>(emptyList())
    val suscripciones: StateFlow<List<Suscripcion>> = _suscripciones.asStateFlow()

    fun setSuscripciones(nuevas: List<Suscripcion>) {
        _suscripciones.value = nuevas
    }

    fun agregar(s: Suscripcion) {
        _suscripciones.value = _suscripciones.value + s
    }

    fun eliminarPorId(id: String) {
        _suscripciones.value = _suscripciones.value.filterNot { it.id == id }
    }

    fun cambiarEstado(id: String, activa: Boolean) {
        _suscripciones.value = _suscripciones.value.map { suscripcion ->
            if (suscripcion.id == id) {
                suscripcion.activa = activa
            }
            suscripcion
        }
    }

    fun obtenerPorId(id: String): Suscripcion? {
        return _suscripciones.value.firstOrNull { it.id == id }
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
        proximosPagos(3).forEach { suscripcion ->
            val dias = suscripcion.diasHastaProximoPago()
            if (dias != null && dias in 0..3) {
                recordatorio.notificar("${suscripcion.nombre} se cobra en $dias dias.")
            }
        }
    }
}
