package com.example.pizzeriaapp

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.ServiceCompat
import com.example.pizzeriaapp.model.repository.RepositorioPizzeria
import com.example.pizzeriaapp.util.Notificaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Servicio en primer plano: sigue el pedido aunque la app quede en segundo plano
class SeguimientoPedidoService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var pedidosActivos = 0

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanal(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getIntExtra(EXTRA_PEDIDO_ID, -1) ?: -1
        val pedido = RepositorioPizzeria.buscarPedido(idPedido)

        val notificacion = Notificaciones.construir(
            this,
            "Siguiendo pedidos",
            "Luigi's Pizza avisará cuando el pedido llegue",
            android.R.drawable.stat_sys_download
        )
        ServiceCompat.startForeground(
            this,
            ID_SEGUIMIENTO,
            notificacion,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )

        pedidosActivos++
        scope.launch {
            try {
                if (pedido != null) {
                    // Aviso 1: el pedido va en camino
                    val repartidor = pedido.repartidor ?: "tu repartidor"
                    Notificaciones.mostrar(
                        this@SeguimientoPedidoService,
                        ID_AVISO + pedido.id,
                        "Tu pedido #${pedido.id} va en camino",
                        "Hola ${pedido.cliente}, $repartidor va hacia ${pedido.direccion}"
                    )
                    Log.i(TAG, "Pedido #${pedido.id} en camino")

                    // Pausa para dar tiempo a pasar la app a segundo plano
                    delay(15_000)

                    // Aviso 2: el pedido llegó (solo si no lo cancelaron)
                    if (RepositorioPizzeria.marcarEntregado(pedido.id)) {
                        Notificaciones.mostrar(
                            this@SeguimientoPedidoService,
                            ID_AVISO + pedido.id,
                            "Tu pedido #${pedido.id} ha llegado",
                            "Que lo disfrutes, ${pedido.cliente}"
                        )
                        Log.i(TAG, "Pedido #${pedido.id} entregado")
                    }
                }
            } finally {
                pedidosActivos--
                if (pedidosActivos == 0) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_PEDIDO_ID = "com.example.pizzeriaapp.extra.PEDIDO_ID"
        private const val ID_SEGUIMIENTO = 1
        private const val ID_AVISO = 100
        private const val TAG = "SeguimientoPedido"
    }
}
