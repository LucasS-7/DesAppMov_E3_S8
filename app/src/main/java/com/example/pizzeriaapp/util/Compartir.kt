package com.example.pizzeriaapp.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.pizzeriaapp.PedidosProvider
import com.example.pizzeriaapp.model.Pedido
import java.io.File
import java.io.IOException

// Intent implícito: Android muestra las apps que pueden recibir el texto
fun compartirPedido(contexto: Context, pedido: Pedido) {
    val texto = "Pedido #${pedido.id} de Luigi's Pizza\n" +
        "Cliente: ${pedido.cliente}\n" +
        "Pizza: ${pedido.cantidad} x ${pedido.pizza}\n" +
        "Dirección: ${pedido.direccion}\n" +
        "Estado: ${pedido.estado.texto}\n" +
        "Total: ${formatoPesos(pedido.total)}"

    val enviar = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.id}")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    contexto.startActivity(Intent.createChooser(enviar, "Compartir pedido"))
}

// Lee los pedidos desde el content provider, arma un CSV y lo comparte con un FileProvider
fun exportarPedidosCsv(contexto: Context) {
    val lineas = mutableListOf("id,cliente,pizza,cantidad,total,estado")

    val cursor = contexto.contentResolver.query(PedidosProvider.CONTENT_URI, null, null, null, null)
    cursor?.use {
        while (it.moveToNext()) {
            lineas.add(
                "${it.getInt(0)},${it.getString(1)},${it.getString(2)}," +
                    "${it.getInt(3)},${it.getInt(4)},${it.getString(5)}"
            )
        }
    }

    try {
        val carpeta = File(contexto.cacheDir, "exportaciones")
        carpeta.mkdirs()
        val archivo = File.createTempFile("pedidos-", ".csv", carpeta)
        archivo.writeText(lineas.joinToString("\n") + "\n")

        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.csv", archivo)
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        contexto.startActivity(Intent.createChooser(enviar, "Exportar pedidos"))
    } catch (error: IOException) {
        Toast.makeText(contexto, "No se pudo exportar el archivo", Toast.LENGTH_SHORT).show()
    }
}
