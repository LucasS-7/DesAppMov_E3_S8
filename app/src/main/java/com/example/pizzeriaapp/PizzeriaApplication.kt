package com.example.pizzeriaapp

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat

class PizzeriaApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Intent filter: eventos de red, modo avión y la acción de prueba
        val filtro = IntentFilter().apply {
            addAction("android.net.conn.CONNECTIVITY_CHANGE")
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(ConectividadReceiver.ACCION_PRUEBA)
        }
        ContextCompat.registerReceiver(
            this,
            ConectividadReceiver(),
            filtro,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }
}
