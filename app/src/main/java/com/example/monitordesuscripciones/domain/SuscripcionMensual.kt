package com.example.monitordesuscripciones.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate
import kotlin.math.min

@Serializable
@SerialName("mensual")
class SuscripcionMensual(
    override val id: String = Suscripcion.nuevoId(),
    override var nombre: String,
    override var costo: Double,
    @Serializable(with = LocalDateSerializer::class)
    override var fechaInicio: LocalDate,
    override var activa: Boolean = true,
    val diaDelMes: Int = fechaInicio.dayOfMonth
) : Suscripcion() {

    override fun calcularProximoPago(): LocalDate? {
        if (!activa) return null
        val hoy = LocalDate.now()
        val diaEfectivo = min(diaDelMes, hoy.lengthOfMonth())
        var proximo = hoy.withDayOfMonth(diaEfectivo)
        if (proximo.isBefore(hoy) || proximo == hoy) {
            proximo = proximo.plusMonths(1)
            val diaAjustado = min(diaDelMes, proximo.lengthOfMonth())
            proximo = proximo.withDayOfMonth(diaAjustado)
        }
        return proximo
    }

    override fun costoMensualEquivalente() = costo

    override fun tipoCiclo(): String = "Mensual"
}
