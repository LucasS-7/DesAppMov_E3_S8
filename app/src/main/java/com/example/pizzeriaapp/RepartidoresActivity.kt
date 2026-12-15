package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.view.PantallaRepartidores
import com.example.pizzeriaapp.viewmodel.PizzeriaViewModel
import com.example.pizzeriaapp.viewmodel.pizzeriaViewModelFactory

class RepartidoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                RaizRepartidores(alVolver = { finish() })
            }
        }
    }
}

@Composable
private fun RaizRepartidores(
    alVolver: () -> Unit,
    pizzeriaViewModel: PizzeriaViewModel = viewModel(factory = pizzeriaViewModelFactory)
) {
    val repartidores by pizzeriaViewModel.repartidores.observeAsState(emptyList())
    val pedidos by pizzeriaViewModel.pedidos.observeAsState(emptyList())

    PantallaRepartidores(repartidores = repartidores, pedidos = pedidos, alVolver = alVolver)
}
