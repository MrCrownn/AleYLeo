package com.aleyleo.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.aleyleo.app.model.ProductoImagen
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoImagenDao {

    @Insert
    suspend fun insertar(imagen: ProductoImagen): Long

    @Insert
    suspend fun insertarTodas(imagenes: List<ProductoImagen>)

    @Update
    suspend fun actualizar(imagen: ProductoImagen)

    @Delete
    suspend fun eliminar(imagen: ProductoImagen)

    @Query("SELECT * FROM producto_imagen WHERE productoId = :productoId ORDER BY orden ASC, id ASC")
    fun listarPorProducto(productoId: Int): Flow<List<ProductoImagen>>

    @Query("SELECT * FROM producto_imagen WHERE productoId = :productoId ORDER BY orden ASC, id ASC")
    suspend fun listarPorProductoAhora(productoId: Int): List<ProductoImagen>

    @Query("SELECT * FROM producto_imagen ORDER BY productoId ASC, orden ASC, id ASC")
    fun listarTodas(): Flow<List<ProductoImagen>>

    @Query("SELECT * FROM producto_imagen ORDER BY productoId ASC, orden ASC, id ASC")
    suspend fun listarTodasAhora(): List<ProductoImagen>

    @Query("SELECT * FROM producto_imagen WHERE id = :id")
    suspend fun buscarPorId(id: Int): ProductoImagen?

    @Query("SELECT COUNT(*) FROM producto_imagen WHERE productoId = :productoId")
    suspend fun contar(productoId: Int): Int

    @Query("SELECT MAX(orden) FROM producto_imagen WHERE productoId = :productoId")
    suspend fun maxOrden(productoId: Int): Int?

    @Query("UPDATE producto_imagen SET orden = :orden WHERE id = :id")
    suspend fun actualizarOrden(id: Int, orden: Int)

    @Query("DELETE FROM producto_imagen WHERE productoId = :productoId")
    suspend fun eliminarPorProducto(productoId: Int)

    @Transaction
    suspend fun reordenar(productoId: Int, idsEnOrden: List<Int>) {
        idsEnOrden.forEachIndexed { indice, id ->
            actualizarOrden(id, indice)
        }
    }
}
