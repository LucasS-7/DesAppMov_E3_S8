package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.model.Cliente
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PizzaMenu
import com.example.pizzeriaapp.model.Repartidor
import com.example.pizzeriaapp.model.repository.RepositorioPizzeria
import com.example.pizzeriaapp.model.repository.ResultadoDespacho

class PizzeriaViewModel(private val repositorio: RepositorioPizzeria) : ViewModel() {

    val pedidos: LiveData<List<Pedido>> = repositorio.pedidos
    val clientes: LiveData<List<Cliente>> = repositorio.clientes
    val repartidores: LiveData<List<Repartidor>> = repositorio.repartidores
    val sincronizacion: LiveData<String> = repositorio.sincronizacion

    val menu: List<PizzaMenu> = repositorio.menu

    fun crearPedido(
        cliente: String,
        telefono: String,
        direccion: String,
        pizza: PizzaMenu,
        cantidad: Int
    ): Pedido {
        return repositorio.crearPedido(cliente, telefono, direccion, pizza, cantidad)
    }

    fun despachar(id: Int): ResultadoDespacho {
        return repositorio.pasarAEnCamino(id)
    }

    fun cancelar(id: Int): Boolean {
        return repositorio.cancelarPedido(id)
    }
}

val pizzeriaViewModelFactory = viewModelFactory {
    initializer {
        PizzeriaViewModel(RepositorioPizzeria)
    }
}
