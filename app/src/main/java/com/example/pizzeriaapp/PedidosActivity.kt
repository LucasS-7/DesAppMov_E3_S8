package com.example.pizzeriaapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.model.repository.ResultadoDespacho
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.util.compartirPedido
import com.example.pizzeriaapp.util.exportarPedidosCsv
import com.example.pizzeriaapp.view.PantallaPedidos
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModel
import com.example.pizzeriaapp.viewmodel.pizzeriaViewModelFactory

class PedidosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Si se abrió desde un enlace luigispizza://pedido/1, el número del final es el pedido
        val idEnlace = intent.data?.lastPathSegment?.toIntOrNull()

        setContent {
            PizzeriaAppTheme {
                RaizPedidos(idEnlace = idEnlace, alVolver = { finish() })
            }
        }
    }
}

@Composable
private fun RaizPedidos(
    idEnlace: Int?,
    alVolver: () -> Unit,
    pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = pizzeriaViewModelFactory)
) {
    val contexto = LocalContext.current
    val pedidos by pizzeriaViewModel.pedidos.observeAsState(emptyList())

    val mensajeEnlace = idEnlace?.let { id ->
        if (pedidos.any { it.id == id }) {
            "Abierto desde un enlace de confirmación: pedido #$id"
        } else {
            "El pedido #$id del enlace no existe"
        }
    }

    PantallaPedidos(
        pedidos = pedidos,
        pedidoDestacado = idEnlace,
        mensajeEnlace = mensajeEnlace,
        alActualizar = { pedido ->
            when (pizzeriaViewModel.despachar(pedido.id)) {
                ResultadoDespacho.OK -> {
                    // Intent explícito que inicia el servicio de seguimiento
                    val seguimiento = Intent(contexto, SeguimientoPedidoService::class.java)
                        .putExtra(SeguimientoPedidoService.EXTRA_PEDIDO_ID, pedido.id)
                    contexto.startForegroundService(seguimiento)
                    Toast.makeText(contexto, "Pedido #${pedido.id} en camino", Toast.LENGTH_SHORT).show()
                }
                ResultadoDespacho.SIN_REPARTIDOR -> {
                    Toast.makeText(contexto, "No hay repartidores disponibles", Toast.LENGTH_SHORT).show()
                }
                ResultadoDespacho.NO_APLICA -> {
                    Toast.makeText(contexto, "Este pedido ya no se puede actualizar", Toast.LENGTH_SHORT).show()
                }
            }
        },
        alCancelar = { pedido ->
            val cancelado = pizzeriaViewModel.cancelar(pedido.id)
            val mensaje = if (cancelado) "Pedido #${pedido.id} cancelado" else "No se puede cancelar este pedido"
            Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show()
        },
        alCompartir = { pedido -> compartirPedido(contexto, pedido) },
        alExportar = { exportarPedidosCsv(contexto) },
        alVolver = alVolver
    )
}
