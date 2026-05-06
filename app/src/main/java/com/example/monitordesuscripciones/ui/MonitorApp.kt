package com.example.monitordesuscripciones.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.monitordesuscripciones.ui.navigation.Routes
import com.example.monitordesuscripciones.ui.screen.AlertasScreen
import com.example.monitordesuscripciones.ui.screen.AgregarSuscripcionScreen
import com.example.monitordesuscripciones.ui.screen.DetalleSuscripcionScreen
import com.example.monitordesuscripciones.ui.screen.ListaSuscripcionesScreen

@Composable
fun MonitorApp(viewModel: MonitorViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }

    NavHost(navController = navController, startDestination = Routes.Lista.route) {
        composable(Routes.Lista.route) {
            ListaSuscripcionesScreen(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onAgregar = { navController.navigate(Routes.Agregar.route) },
                onVerAlertas = { navController.navigate(Routes.Alertas.route) },
                onDetalle = { id -> navController.navigate(Routes.Detalle.create(id)) }
            )
        }
        composable(Routes.Agregar.route) {
            AgregarSuscripcionScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.Detalle.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            DetalleSuscripcionScreen(
                viewModel = viewModel,
                id = id,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Alertas.route) {
            AlertasScreen(
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
