package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.util.formatoPesos

@Composable
fun TarjetaPedido(
    pedido: Pedido,
    destacado: Boolean,
    alActualizar: () -> Unit,
    alCancelar: () -> Unit,
    alCompartir: () -> Unit
) {
    val colorTarjeta = if (destacado) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = pedido.cliente, style = MaterialTheme.typography.titleMedium)
            Text(text = "Pedido #${pedido.id} - ${pedido.cantidad} x Pizza ${pedido.pizza}")
            Text(text = "Estado: ${pedido.estado.texto}")
            pedido.repartidor?.let { Text(text = "Repartidor: $it") }
            Text(text = "Total: ${formatoPesos(pedido.total)}")

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = alActualizar,
                    enabled = pedido.estado == EstadoPedido.EN_PREPARACION
                ) {
                    Text("Actualizar")
                }
                OutlinedButton(
                    onClick = alCancelar,
                    enabled = pedido.estado == EstadoPedido.EN_PREPARACION ||
                        pedido.estado == EstadoPedido.EN_CAMINO
                ) {
                    Text("Cancelar")
                }
                TextButton(onClick = alCompartir) {
                    Text("Compartir")
                }
            }
        }
    }
}

@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    pedidoDestacado: Int?,
    mensajeEnlace: String?,
    alActualizar: (Pedido) -> Unit,
    alCancelar: (Pedido) -> Unit,
    alCompartir: (Pedido) -> Unit,
    alExportar: () -> Unit,
    alVolver: () -> Unit
) {
    PantallaBase(
        titulo = "Pedidos",
        alVolver = alVolver,
        acciones = {
            TextButton(onClick = alExportar) {
                Text("Exportar CSV")
            }
        }
    ) { innerPadding ->
        // LazyColumn solo dibuja los pedidos que se ven en pantalla
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mensajeEnlace != null) {
                item {
                    Text(text = mensajeEnlace, color = MaterialTheme.colorScheme.primary)
                }
            }
            if (pedidos.isEmpty()) {
                item {
                    Text(text = "Todavía no hay pedidos registrados.")
                }
            }
            items(pedidos, key = { it.id }) { pedido ->
                TarjetaPedido(
                    pedido = pedido,
                    destacado = pedido.id == pedidoDestacado,
                    alActualizar = { alActualizar(pedido) },
                    alCancelar = { alCancelar(pedido) },
                    alCompartir = { alCompartir(pedido) }
                )
            }
        }
    }
}
