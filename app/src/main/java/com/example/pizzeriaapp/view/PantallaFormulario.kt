package com.example.pizzeriaapp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.util.errorCantidad
import com.example.pizzeriaapp.util.errorDireccion
import com.example.pizzeriaapp.util.errorNombre
import com.example.pizzeriaapp.util.errorTelefono
import com.example.pizzeriaapp.util.formatearTelefono
import com.example.pizzeriaapp.util.formatoPesos

@Composable
fun CampoValidado(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text
) {
    // La validación se hace mientras se escribe: el error aparece apenas el texto es incorrecto
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = valor.isNotEmpty() && error != null,
        supportingText = {
            if (valor.isNotEmpty() && error != null) {
                Text(error)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun PantallaFormulario(
    menu: List<PizzaMenu>,
    alConfirmar: (String, String, String, PizzaMenu, Int) -> Unit,
    alVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var pizzaElegida by remember { mutableStateOf<PizzaMenu?>(null) }

    val formularioValido = errorNombre(nombre) == null &&
        errorTelefono(telefono) == null &&
        errorDireccion(direccion) == null &&
        errorCantidad(cantidad) == null &&
        pizzaElegida != null

    val total = (pizzaElegida?.precio ?: 0) * (cantidad.toIntOrNull() ?: 0)

    PantallaBase(titulo = "Nuevo pedido", alVolver = alVolver) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoValidado(nombre, { nombre = it }, "Nombre del cliente", errorNombre(nombre))
                CampoValidado(
                    telefono, { telefono = it }, "Teléfono (9 dígitos)",
                    errorTelefono(telefono), KeyboardType.Phone
                )
                CampoValidado(direccion, { direccion = it }, "Dirección de entrega", errorDireccion(direccion))
                CampoValidado(
                    cantidad, { cantidad = it }, "Cantidad (1 a 20)",
                    errorCantidad(cantidad), KeyboardType.Number
                )

                Text(text = "Elige la pizza", style = MaterialTheme.typography.titleMedium)
                for (pizza in menu) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = pizzaElegida == pizza,
                            onClick = { pizzaElegida = pizza }
                        )
                        Text(text = "${pizza.nombre} - ${formatoPesos(pizza.precio)}")
                    }
                }

                Text(text = "Total: ${formatoPesos(total)}", style = MaterialTheme.typography.titleMedium)

                Button(
                    onClick = {
                        pizzaElegida?.let { pizza ->
                            alConfirmar(
                                nombre.trim(),
                                formatearTelefono(telefono),
                                direccion.trim(),
                                pizza,
                                cantidad.toInt()
                            )
                        }
                    },
                    enabled = formularioValido,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirmar pedido")
                }
            }
        }
    }
}
