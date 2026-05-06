package com.example.monitordesuscripciones.ui.navigation

sealed class Routes(val route: String) {
    data object Lista : Routes("lista")
    data object Agregar : Routes("agregar")
    data object Alertas : Routes("alertas")
    data object Detalle : Routes("detalle/{id}") {
        fun create(id: String): String = "detalle/$id"
    }
}
