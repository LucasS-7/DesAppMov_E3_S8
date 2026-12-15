package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.view.PantallaPrincipal
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModel
import com.example.pizzeriaapp.viewmodel.pizzeriaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                RaizPrincipal()
            }
        }
    }
}

@Composable
private fun RaizPrincipal(
    pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = pizzeriaViewModelFactory)
) {
    val contexto = LocalContext.current
    val pedidos by pizzeriaViewModel.pedidos.observeAsState(emptyList())
    val sincronizacion by pizzeriaViewModel.sincronizacion.observeAsState("Sin sincronizar")

    // En Android 13 o superior hay que pedir permiso para mostrar notificaciones
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        val sinPermiso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && sinPermiso) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    PantallaPrincipal(
        pedidos = pedidos,
        sincronizacion = sincronizacion,
        // Intents explícitos: indican la actividad de destino
        alNuevoPedido = {
            contexto.startActivity(Intent(contexto, FormularioPedidoActivity::class.java))
        },
        alVerPedidos = {
            contexto.startActivity(Intent(contexto, PedidosActivity::class.java))
        },
        alVerClientes = {
            contexto.startActivity(Intent(contexto, ClientesActivity::class.java))
        },
        alVerRepartidores = {
            contexto.startActivity(Intent(contexto, RepartidoresActivity::class.java))
        },
        // Envía la acción de prueba que escucha el broadcast receiver
        alProbarReceptor = {
            val prueba = Intent(ConectividadReceiver.ACCION_PRUEBA).setPackage(contexto.packageName)
            contexto.sendBroadcast(prueba)
        }
    )
}
