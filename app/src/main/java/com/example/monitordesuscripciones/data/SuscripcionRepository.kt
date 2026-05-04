package com.example.monitordesuscripciones.data

import android.content.Context
import com.example.monitordesuscripciones.domain.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

private val module = SerializersModule {
    polymorphic(Suscripcion::class) {
        subclass(SuscripcionMensual::class)
        subclass(SuscripcionAnual::class)
        subclass(SuscripcionPersonalizada::class)
    }
}

private val json = Json {
    ignoreUnknownKeys = true
    serializersModule = module
}

class SuscripcionRepository(private val context: Context) {

    fun guardar(suscripciones: List<Suscripcion>) {
        val jsonString = json.encodeToString(suscripciones)
        context.openFileOutput("suscripciones.json", Context.MODE_PRIVATE).use {
            it.write(jsonString.toByteArray())
        }
    }

    fun cargar(): List<Suscripcion> {
        return try {
            val jsonString = context.openFileInput("suscripciones.json").bufferedReader().readText()
            json.decodeFromString<List<Suscripcion>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
