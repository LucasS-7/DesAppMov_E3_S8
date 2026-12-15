package com.example.pizzeriaapp.model

data class Pedido(
    val id: Int,
    val cliente: String,
    val telefono: String,
    val direccion: String,
    val pizza: String,
    val cantidad: Int,
    val total: Int,
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidor: String? = null
)
