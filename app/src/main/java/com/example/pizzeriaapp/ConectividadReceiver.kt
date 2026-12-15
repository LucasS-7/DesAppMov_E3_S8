package com.example.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.widget.Toast
import com.example.pizzeriaapp.model.repository.RepositorioPizzeria
import com.example.pizzeriaapp.util.Notificaciones
import java.time.LocalTime

// Broadcast receiver: avisa cuando cambia la red y sincroniza los pedidos si hay Wi-Fi
class ConectividadReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val hayWifi = intent.action == ACCION_PRUEBA || estaEnWifi(context)

        val mensaje = if (hayWifi) {
            "Conectado a Wi-Fi: sincronizando pedidos"
        } else {
            "Sin Wi-Fi: los pedidos se sincronizarán después"
        }

        Log.i(TAG, mensaje)
        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
        Notificaciones.mostrar(context, ID_NOTIFICACION, "Luigi's Pizza", mensaje)

        if (hayWifi) {
            RepositorioPizzeria.registrarSincronizacion(LocalTime.now().withNano(0).toString())
        }
    }

    private fun estaEnWifi(context: Context): Boolean {
        val administrador = context.getSystemService(ConnectivityManager::class.java)
        val red = administrador.activeNetwork ?: return false
        val capacidades = administrador.getNetworkCapabilities(red) ?: return false
        return capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    companion object {
        const val ACCION_PRUEBA = "com.example.pizzeriaapp.ACCION_PRUEBA_WIFI"
        private const val ID_NOTIFICACION = 300
        private const val TAG = "ConectividadReceiver"
    }
}
