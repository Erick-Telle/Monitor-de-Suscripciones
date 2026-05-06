 package com.example.monitordesuscripciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.monitordesuscripciones.ui.MonitorApp
import com.example.monitordesuscripciones.ui.theme.MonitorDeSuscripcionesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MonitorDeSuscripcionesTheme {
                MonitorApp()
            }
        }
    }
}