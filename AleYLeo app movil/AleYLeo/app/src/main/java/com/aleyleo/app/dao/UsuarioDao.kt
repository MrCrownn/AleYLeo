package com.aleyleo.app.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.aleyleo.app.model.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Update
    suspend fun usuarioActualizar(usuario: Usuario)

    @Query("SELECT * FROM usuario ORDER BY id ASC")
    fun usuarioListar(): Flow<List<Usuario>>
}
