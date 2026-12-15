package com.example.pizzeriaapp.model.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.EstadoPedido
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Repartidor

enum class ResultadoDespacho { OK, SIN_REPARTIDOR, NO_APLICA }

// Datos en memoria. Los comparten las actividades, el servicio, el provider y el receiver
object RepositorioPizzeria {

    val menu = listOf(
        PizzaMenu("Margarita", 8990),
        PizzaMenu("Pepperoni", 10990),
        PizzaMenu("Hawaiana", 10490),
        PizzaMenu("Cuatro Quesos", 11990)
    )

    private var pedidosActuales = listOf(
        Pedido(1, "Alex Muñoz", "+56 9 4281 7356", "Av. Los Alerces 1540", "Pepperoni", 2, 21980),
        Pedido(
            2, "Leticia Vidal", "+56 9 6820 5473", "Pasaje Los Olmos 238", "Margarita", 1, 8990,
            EstadoPedido.ENTREGADO, "Diego Araya"
        )
    )

    private var clientesActuales = listOf(
        Cliente("Alex Muñoz", "+56 9 4281 7356"),
        Cliente("Leticia Vidal", "+56 9 6820 5473")
    )

    private var repartidoresActuales = listOf(
        Repartidor(1, "Diego Araya", "+56 9 5137 2086"),
        Repartidor(2, "Paula Gómez", "+56 9 7392 4015"),
        Repartidor(3, "Ignacio Soto", "+56 9 8264 1730")
    )

    private val _pedidos = MutableLiveData(pedidosActuales)
    private val _clientes = MutableLiveData(clientesActuales)
    private val _repartidores = MutableLiveData(repartidoresActuales)
    private val _sincronizacion = MutableLiveData("Sin sincronizar")

    val pedidos: LiveData<List<Pedido>> = _pedidos
    val clientes: LiveData<List<Cliente>> = _clientes
    val repartidores: LiveData<List<Repartidor>> = _repartidores
    val sincronizacion: LiveData<String> = _sincronizacion

    fun listarPedidos(): List<Pedido> {
        return pedidosActuales
    }

    fun buscarPedido(id: Int): Pedido? {
        return pedidosActuales.find { it.id == id }
    }

    private fun cambiarPedidos(lista: List<Pedido>) {
        pedidosActuales = lista
        _pedidos.postValue(lista)
    }

    private fun cambiarRepartidores(lista: List<Repartidor>) {
        repartidoresActuales = lista
        _repartidores.postValue(lista)
    }

    @Synchronized
    fun crearPedido(
        cliente: String,
        telefono: String,
        direccion: String,
        pizza: PizzaMenu,
        cantidad: Int
    ): Pedido {
        val nuevoId = (pedidosActuales.maxOfOrNull { it.id } ?: 0) + 1
        val pedido = Pedido(nuevoId, cliente, telefono, direccion, pizza.nombre, cantidad, pizza.precio * cantidad)
        cambiarPedidos(pedidosActuales + pedido)

        if (clientesActuales.none { it.nombre.equals(cliente, ignoreCase = true) }) {
            clientesActuales = clientesActuales + Cliente(cliente, telefono)
            _clientes.postValue(clientesActuales)
        }
        return pedido
    }

    // Pasa el pedido a "En camino" y le asigna el primer repartidor libre
    @Synchronized
    fun pasarAEnCamino(id: Int): ResultadoDespacho {
        val pedido = buscarPedido(id) ?: return ResultadoDespacho.NO_APLICA
        if (pedido.estado != EstadoPedido.EN_PREPARACION) return ResultadoDespacho.NO_APLICA

        val repartidor = repartidoresActuales.find { it.pedidoActual == null }
            ?: return ResultadoDespacho.SIN_REPARTIDOR

        cambiarRepartidores(repartidoresActuales.map {
            if (it.id == repartidor.id) it.copy(pedidoActual = id) else it
        })
        cambiarPedidos(pedidosActuales.map {
            if (it.id == id) it.copy(estado = EstadoPedido.EN_CAMINO, repartidor = repartidor.nombre) else it
        })
        return ResultadoDespacho.OK
    }

    // Lo usa el servicio cuando el pedido llega. Devuelve false si ya no estaba en camino
    @Synchronized
    fun marcarEntregado(id: Int): Boolean {
        val pedido = buscarPedido(id) ?: return false
        if (pedido.estado != EstadoPedido.EN_CAMINO) return false

        cambiarPedidos(pedidosActuales.map {
            if (it.id == id) it.copy(estado = EstadoPedido.ENTREGADO) else it
        })
        liberarRepartidor(id)
        return true
    }

    @Synchronized
    fun cancelarPedido(id: Int): Boolean {
        val pedido = buscarPedido(id) ?: return false
        if (pedido.estado != EstadoPedido.EN_PREPARACION && pedido.estado != EstadoPedido.EN_CAMINO) return false

        cambiarPedidos(pedidosActuales.map {
            if (it.id == id) it.copy(estado = EstadoPedido.CANCELADO) else it
        })
        liberarRepartidor(id)
        return true
    }

    private fun liberarRepartidor(idPedido: Int) {
        cambiarRepartidores(repartidoresActuales.map {
            if (it.pedidoActual == idPedido) it.copy(pedidoActual = null) else it
        })
    }

    fun registrarSincronizacion(hora: String) {
        _sincronizacion.postValue("Última sincronización: $hora")
    }
}
