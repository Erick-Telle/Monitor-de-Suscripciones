package com.example.monitordesuscripciones.data

import android.content.Context
import com.example.monitordesuscripciones.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.encodeToString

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
    classDiscriminator = "type"
    prettyPrint = true
}

class SuscripcionRepository(private val context: Context) {
    private val fileName = "suscripciones.json"
    private val listSerializer = ListSerializer(PolymorphicSerializer(Suscripcion::class))

    suspend fun guardar(suscripciones: List<Suscripcion>) = withContext(Dispatchers.IO) {
        val jsonString = json.encodeToString(listSerializer, suscripciones)
        context.openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
            output.write(jsonString.toByteArray())
        }
    }

    suspend fun cargar(): List<Suscripcion> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.openFileInput(fileName).bufferedReader().use { it.readText() }
            json.decodeFromString(listSerializer, jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
