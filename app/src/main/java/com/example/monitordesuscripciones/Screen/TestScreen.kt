package com.example.monitordesuscripciones.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier.Element
import com.example.monitordesuscripciones.domain.*
import java.time.LocalDate

@Composable
fun TestScreen() {
    // Implementación simple de Recordatorio para pruebas
    val recordatorio = remember {
        object : Recordatorio {
            override fun notificar(mensaje: String) {
                println("NOTIFICACIÓN: $mensaje")
            }
        }
    }
    
    val gestor = remember { GestorSuscripciones(recordatorio) }
    val suscripciones by gestor.suscripciones.collectAsState()
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Prueba de Suscripciones", style = MaterialTheme.typography.headlineMedium)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Gasto Mensual Total: $${String.format("%.2f", gestor.gastoMensualTotal())}")
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                gestor.agregar(SuscripcionMensual("Netflix", 15.99, LocalDate.now()))
            }) { Text("+ Mensual") }
            
            Button(onClick = {
                gestor.agregar(SuscripcionAnual("Disney+", 89.90, LocalDate.now()))
            }) { Text("+ Anual") }
        }
        
        Button(onClick = {
            gestor.agregar(SuscripcionPersonalizada("Gym", 30.0, LocalDate.now(), activa = true, diasCiclo = 45))
        }) { Text("+ Personalizada (45 días)") }

        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(suscripciones) { s ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(s.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("Costo: $${s.costo}")
                        Text("Próximo pago: ${s.calcularProximoPago()}")
                        Text("Días restantes: ${s.diasHastaProximoPago()}")
                        
                        Row {
                            Button(onClick = { gestor.eliminar(s) }) { Text("Eliminar") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = { 
                                if (s.activa) gestor.cancelar(s) else gestor.reactivar(s) 
                            }) { 
                                Text(if (s.activa) "Desactivar" else "Activar") 
                            }
                        }
                    }
                }
            }
        }
    }
}
