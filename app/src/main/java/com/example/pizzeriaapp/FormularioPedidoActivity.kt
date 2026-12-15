package com.example.pizzeriaapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.view.PantallaFormulario
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModel
import com.example.pizzeriaapp.viewmodel.pizzeriaViewModelFactory

class FormularioPedidoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                RaizFormulario(alVolver = { finish() })
            }
        }
    }
}

@Composable
private fun RaizFormulario(
    alVolver: () -> Unit,
    pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = pizzeriaViewModelFactory)
) {
    val contexto = LocalContext.current

    PantallaFormulario(
        menu = pizzeriaViewModel.menu,
        alVolver = alVolver,
        alConfirmar = { cliente, telefono, direccion, pizza, cantidad ->
            val pedido = pizzeriaViewModel.crearPedido(cliente, telefono, direccion, pizza, cantidad)
            Toast.makeText(contexto, "Pedido #${pedido.id} creado", Toast.LENGTH_SHORT).show()
            alVolver()
        }
    )
}
