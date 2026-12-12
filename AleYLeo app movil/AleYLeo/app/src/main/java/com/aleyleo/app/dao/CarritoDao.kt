package com.aleyleo.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.aleyleo.app.model.CarritoItem
import kotlinx.coroutines.flow.Flow

@Dao
interface CarritoDao {
    @Insert
    suspend fun carritoAlmacenar(item: CarritoItem)

    @Update
    suspend fun carritoActualizar(item: CarritoItem)

    @Delete
    suspend fun carritoEliminar(item: CarritoItem)

    @Query("SELECT * FROM carrito WHERE usuarioId = :usuarioId ORDER BY id ASC")
    fun carritoListar(usuarioId: Int): Flow<List<CarritoItem>>

    @Query("SELECT * FROM carrito WHERE usuarioId = :usuarioId ORDER BY id ASC")
    suspend fun carritoListarAhora(usuarioId: Int): List<CarritoItem>

    @Query("DELETE FROM carrito WHERE usuarioId = :usuarioId")
    suspend fun carritoVaciar(usuarioId: Int)

    @Query("DELETE FROM carrito WHERE productoId = :productoId")
    suspend fun carritoEliminarPorProducto(productoId: Int)

    /**
     * Al iniciar sesión, el carrito de invitado pasa a la cuenta de la clienta.
     * Si la pieza ya estaba en su carrito, se suman las cantidades.
     */
    @Transaction
    suspend fun fusionarCarritoInvitado(usuarioId: Int) {
        if (usuarioId <= 0) return
        val invitado = carritoListarAhora(0)
        if (invitado.isEmpty()) return

        val actuales = carritoListarAhora(usuarioId).associateBy { it.productoId }
        invitado.forEach { item ->
            val existente = actuales[item.productoId]
            if (existente != null) {
                carritoActualizar(existente.copy(cantidad = existente.cantidad + item.cantidad))
                carritoEliminar(item)
            } else {
                carritoActualizar(item.copy(usuarioId = usuarioId))
            }
        }
    }
}
