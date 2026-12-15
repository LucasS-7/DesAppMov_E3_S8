package com.example.pizzeriaapp.util

// Cada función devuelve el mensaje de error, o null si el dato está bien

fun errorNombre(nombre: String): String? {
    return when {
        nombre.isBlank() -> "Escribe el nombre"
        nombre.trim().length < 3 -> "Debe tener al menos 3 letras"
        nombre.any { it.isDigit() } -> "No puede tener números"
        else -> null
    }
}

fun errorTelefono(telefono: String): String? {
    val digitos = telefono.filter { it.isDigit() }
    return when {
        telefono.isBlank() -> "Escribe el teléfono"
        telefono.any { it.isLetter() } -> "Solo se permiten números"
        digitos.length != 9 -> "Debe tener 9 dígitos, por ejemplo 942817356"
        !digitos.startsWith("9") -> "Debe empezar con 9"
        else -> null
    }
}

fun errorDireccion(direccion: String): String? {
    return when {
        direccion.isBlank() -> "Escribe la dirección"
        direccion.trim().length < 5 -> "Debe tener al menos 5 caracteres"
        else -> null
    }
}

fun errorCantidad(texto: String): String? {
    val cantidad = texto.toIntOrNull()
    return when {
        cantidad == null -> "Escribe un número"
        cantidad < 1 || cantidad > 20 -> "Debe estar entre 1 y 20"
        else -> null
    }
}

// 942817356 queda como +56 9 4281 7356
fun formatearTelefono(telefono: String): String {
    val d = telefono.filter { it.isDigit() }
    return "+56 ${d[0]} ${d.substring(1, 5)} ${d.substring(5)}"
}

fun formatoPesos(monto: Int): String {
    return "\$" + "%,d".format(monto)
}
