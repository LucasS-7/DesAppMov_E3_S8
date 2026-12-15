package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.Repartidor

@Composable
fun PantallaRepartidores(
    repartidores: List<Repartidor>,
    pedidos: List<Pedido>,
    alVolver: () -> Unit
) {
    PantallaBase(titulo = "Repartidores", alVolver = alVolver) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(repartidores, key = { it.id }) { repartidor ->
                // Si tiene un pedido asignado se muestra el seguimiento, si no está disponible
                val pedido = pedidos.find { it.id == repartidor.pedidoActual }
                val estado = if (pedido != null) {
                    "Entregando el pedido #${pedido.id} a ${pedido.cliente}"
                } else {
                    "Disponible"
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = repartidor.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(text = "Teléfono: ${repartidor.telefono}")
                        Text(text = "Estado: $estado")
                    }
                }
            }
        }
    }
}
