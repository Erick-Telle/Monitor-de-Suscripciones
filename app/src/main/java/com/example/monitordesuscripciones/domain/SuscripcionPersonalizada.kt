package com.example.monitordesuscripciones.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
@SerialName("personalizada")
class SuscripcionPersonalizada(
    override val id: String = Suscripcion.nuevoId(),
    override var nombre: String,
    override var costo: Double,
    @Serializable(with = LocalDateSerializer::class)
    override var fechaInicio: LocalDate,
    override var activa: Boolean = true,
    val diasCiclo: Long
) : Suscripcion() {

    override fun calcularProximoPago(): LocalDate? {
        if (!activa || diasCiclo <= 0L) return null
        val hoy = LocalDate.now()
        var siguiente = fechaInicio
        while (siguiente <= hoy) {
            siguiente = siguiente.plusDays(diasCiclo)
        }
        return siguiente
    }

    override fun costoMensualEquivalente() = if (diasCiclo > 0L) (costo / diasCiclo) * 30.44 else 0.0

    override fun tipoCiclo(): String = "Cada $diasCiclo dias"
}
