package com.example.monitordesuscripciones.domain

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalSerializationApi::class)
@JsonClassDiscriminator("type")
abstract class Suscripcion(
    nombre1: String,
    costo1: Double,
    fechaInicio1: LocalDate,
    activa1: Boolean
) {
    abstract var nombre: String
    abstract var costo: Double
    @Serializable(with = LocalDateSerializer::class)
    abstract var fechaInicio: LocalDate
    abstract var activa: Boolean

    fun diasHastaProximoPago(): Long? {
        val proximo = calcularProximoPago() ?: return null
        val hoy = LocalDate.now()
        return ChronoUnit.DAYS.between(hoy, proximo)
    }

    abstract fun calcularProximoPago(): LocalDate?
    abstract fun costoMensualEquivalente(): Double
}
