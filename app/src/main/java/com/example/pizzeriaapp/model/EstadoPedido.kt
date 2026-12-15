package com.example.pizzeriaapp.model

enum class EstadoPedido(val texto: String) {
    EN_PREPARACION("En preparación"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado")
}
