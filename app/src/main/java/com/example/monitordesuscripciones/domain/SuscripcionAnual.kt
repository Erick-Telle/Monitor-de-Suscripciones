package com.example.monitordesuscripciones.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
@SerialName("anual")
class SuscripcionAnual(
    override val id: String = Suscripcion.nuevoId(),
    override var nombre: String,
    override var costo: Double,
    @Serializable(with = LocalDateSerializer::class)
    override var fechaInicio: LocalDate,
    override var activa: Boolean = true
) : Suscripcion() {

    override fun calcularProximoPago(): LocalDate? {
        if (!activa) return null
        val hoy = LocalDate.now()
        var proximo = fechaInicio.withYear(hoy.year)
        if (proximo.isBefore(hoy) || proximo == hoy) {
            proximo = proximo.plusYears(1)
        }
        return proximo
    }

    override fun costoMensualEquivalente() = costo / 12.0

    override fun tipoCiclo(): String = "Anual"
}
