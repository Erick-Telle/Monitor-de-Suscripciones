package com.example.monitordesuscripciones.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.monitordesuscripciones.data.SuscripcionRepository
import com.example.monitordesuscripciones.domain.GestorSuscripciones
import com.example.monitordesuscripciones.domain.RecordatorioUI
import com.example.monitordesuscripciones.domain.Suscripcion
import com.example.monitordesuscripciones.domain.SuscripcionAnual
import com.example.monitordesuscripciones.domain.SuscripcionMensual
import com.example.monitordesuscripciones.domain.SuscripcionPersonalizada
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MonitorViewModel(application: Application) : AndroidViewModel(application) {
    private val eventosRecordatorio = MutableSharedFlow<String>(extraBufferCapacity = 10)
    private val gestor = GestorSuscripciones(RecordatorioUI { mensaje ->
        eventosRecordatorio.tryEmit(mensaje)
    })
    private val repository = SuscripcionRepository(application.applicationContext)

    val suscripciones: StateFlow<List<Suscripcion>> = gestor.suscripciones
    private val _gastoMensual = MutableStateFlow(0.0)
    val gastoMensualTotal: StateFlow<Double> = _gastoMensual.asStateFlow()
    val mensajes = eventosRecordatorio.asSharedFlow()

    init {
        viewModelScope.launch {
            val cargadas = repository.cargar()
            gestor.setSuscripciones(cargadas)
            recalcularGasto()
            gestor.verificarRecordatorios()
        }
    }

    fun agregarMensual(nombre: String, costo: Double, fechaInicio: LocalDate, diaDelMes: Int) {
        gestor.agregar(
            SuscripcionMensual(
                nombre = nombre,
                costo = costo,
                fechaInicio = fechaInicio,
                diaDelMes = diaDelMes
            )
        )
        persistirCambios()
    }

    fun agregarAnual(nombre: String, costo: Double, fechaInicio: LocalDate) {
        gestor.agregar(
            SuscripcionAnual(
                nombre = nombre,
                costo = costo,
                fechaInicio = fechaInicio
            )
        )
        persistirCambios()
    }

    fun agregarPersonalizada(nombre: String, costo: Double, fechaInicio: LocalDate, diasCiclo: Long) {
        gestor.agregar(
            SuscripcionPersonalizada(
                nombre = nombre,
                costo = costo,
                fechaInicio = fechaInicio,
                diasCiclo = diasCiclo
            )
        )
        persistirCambios()
    }

    fun eliminar(id: String) {
        gestor.eliminarPorId(id)
        persistirCambios()
    }

    fun cambiarEstado(id: String, activa: Boolean) {
        gestor.cambiarEstado(id, activa)
        persistirCambios()
    }

    fun obtenerPorId(id: String): Suscripcion? = gestor.obtenerPorId(id)

    fun proximosPagos(diasLimite: Long = 7): List<Suscripcion> = gestor.proximosPagos(diasLimite)

    fun revisarRecordatorios() {
        gestor.verificarRecordatorios()
    }

    private fun persistirCambios() {
        viewModelScope.launch {
            recalcularGasto()
            repository.guardar(gestor.suscripciones.value)
        }
    }

    private fun recalcularGasto() {
        _gastoMensual.value = gestor.gastoMensualTotal()
    }
}
