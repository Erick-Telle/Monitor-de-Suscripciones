package com.example.monitordesuscripciones.domain

interface Recordatorio {
    fun notificar(mensaje: String)
}

class RecordatorioUI(private val onNotificar: (String) -> Unit) : Recordatorio {
    override fun notificar(mensaje: String) {
        onNotificar(mensaje)
    }
}
