package com.example.pizzeriaapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.R
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido

@Composable
fun PantallaPrincipal(
    pedidos: List<Pedido>,
    sincronizacion: String,
    alNuevoPedido: () -> Unit,
    alVerPedidos: () -> Unit,
    alVerClientes: () -> Unit,
    alVerRepartidores: () -> Unit,
    alProbarReceptor: () -> Unit
) {
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            // widthIn limita el ancho en pantallas grandes y verticalScroll evita cortes en pantallas pequeñas
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_pizza),
                    contentDescription = "Logotipo de Luigi's Pizza",
                    modifier = Modifier.size(140.dp)
                )
                Text(text = "Luigi's Pizza", style = MaterialTheme.typography.headlineMedium)
                Text(text = "La mejor pizzería del país", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Aplicación para gestionar los pedidos, los clientes y los repartidores de la pizzería.",
                    textAlign = TextAlign.Center
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = "Pedidos registrados: ${pedidos.size}")
                        Text(text = "En preparación: ${pedidos.count { it.estado == EstadoPedido.EN_PREPARACION }}")
                        Text(text = "En camino: ${pedidos.count { it.estado == EstadoPedido.EN_CAMINO }}")
                        Text(text = "Entregados: ${pedidos.count { it.estado == EstadoPedido.ENTREGADO }}")
                        Text(text = sincronizacion)
                    }
                }

                Button(onClick = alNuevoPedido, modifier = Modifier.fillMaxWidth()) {
                    Text("Nuevo pedido")
                }
                Button(onClick = alVerPedidos, modifier = Modifier.fillMaxWidth()) {
                    Text("Ver pedidos")
                }
                Button(onClick = alVerClientes, modifier = Modifier.fillMaxWidth()) {
                    Text("Clientes")
                }
                Button(onClick = alVerRepartidores, modifier = Modifier.fillMaxWidth()) {
                    Text("Repartidores")
                }
                OutlinedButton(onClick = alProbarReceptor, modifier = Modifier.fillMaxWidth()) {
                    Text("Probar receptor de red")
                }
            }
        }
    }
}
