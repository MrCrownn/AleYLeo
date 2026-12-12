package com.aleyleo.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.aleyleo.app.model.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Insert
    suspend fun productoAlmacenar(producto: Producto): Long

    @Update
    suspend fun productoActualizar(producto: Producto)

    @Delete
    suspend fun productoEliminar(producto: Producto)

    @Query("SELECT * FROM producto ORDER BY id ASC")
    fun productoListar(): Flow<List<Producto>>

    @Query("SELECT * FROM producto ORDER BY id ASC")
    suspend fun productoListarAhora(): List<Producto>

    @Query("SELECT * FROM producto WHERE id = :id")
    suspend fun productoPorId(id: Int): Producto?

    @Query("SELECT MAX(id) FROM producto")
    suspend fun maxId(): Int?

    @Query("SELECT * FROM producto WHERE esFavorito=1 ORDER BY id ASC")
    fun favoritosListar(): Flow <List<Producto>>

    @Query("SELECT * FROM producto WHERE remoteId = :remoteId LIMIT 1")
    suspend fun productoPorRemoteId(remoteId: Long): Producto?

    @Query("DELETE FROM producto WHERE remoteId IS NULL")
    suspend fun eliminarSinRemoteId()

    @Query("DELETE FROM producto WHERE id NOT IN (SELECT MIN(id) FROM producto GROUP BY remoteId)")
    suspend fun eliminarDuplicadosPorRemoteId()

    @Query("DELETE FROM producto WHERE remoteId NOT IN (:ids)")
    suspend fun eliminarFueraDe(ids: List<Long>)
}
