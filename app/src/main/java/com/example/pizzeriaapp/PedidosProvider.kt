package com.example.pizzeriaapp

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.example.pizzeriaapp.model.repository.RepositorioPizzeria

// Content provider: deja que otras apps lean los pedidos (necesitan el permiso LEER_PEDIDOS)
class PedidosProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor {
        val cursor = MatrixCursor(arrayOf("id", "cliente", "pizza", "cantidad", "total", "estado"))
        for (pedido in RepositorioPizzeria.listarPedidos()) {
            cursor.addRow(
                arrayOf(
                    pedido.id,
                    pedido.cliente,
                    pedido.pizza,
                    pedido.cantidad,
                    pedido.total,
                    pedido.estado.texto
                )
            )
        }
        return cursor
    }

    override fun getType(uri: Uri): String {
        return "vnd.android.cursor.dir/vnd.com.example.pizzeriaapp.pedido"
    }

    // Solo se permite leer
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        return null
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        return 0
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        return 0
    }

    companion object {
        const val AUTORIDAD = "com.example.pizzeriaapp.pedidos"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTORIDAD/pedidos")
    }
}
