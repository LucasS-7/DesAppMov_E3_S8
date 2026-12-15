package com.example.pizzeriaapp.model

data class Repartidor(
    val id: Int,
    val nombre: String,
    val telefono: String,
    val pedidoActual: Int? = null
)
