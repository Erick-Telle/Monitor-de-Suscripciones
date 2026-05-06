package com.example.monitordesuscripciones.domain

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("type")
abstract class Suscripcion {
    abstract val id: String
    abstract var nombre: String
    abstract var costo: Double
    @Serializable(with = LocalDateSerializer::class)
    abstract var fechaInicio: LocalDate
    abstract var activa: Boolean

    fun diasHastaProximoPago(): Long? {
        val proximo = calcularProximoPago() ?: return null
        return ChronoUnit.DAYS.between(LocalDate.now(), proximo)
    }

    abstract fun calcularProximoPago(): LocalDate?
    abstract fun costoMensualEquivalente(): Double
    abstract fun tipoCiclo(): String

    companion object {
        fun nuevoId(): String = UUID.randomUUID().toString()
    }
}
