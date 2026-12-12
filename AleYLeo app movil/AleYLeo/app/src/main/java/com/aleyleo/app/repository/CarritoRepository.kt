package com.aleyleo.app.repository

import com.aleyleo.app.dao.CarritoDao
import com.aleyleo.app.model.CarritoItem
import kotlinx.coroutines.flow.Flow

class CarritoRepository (
    private val carritoDao: CarritoDao
){
    fun itemsCarrito(usuarioId: Int): Flow<List<CarritoItem>> =
        carritoDao.carritoListar(usuarioId)

    suspend fun carritoAlmacenar(item: CarritoItem){
        carritoDao.carritoAlmacenar(item)
    }
    suspend fun carritoActualizar(item: CarritoItem){
        carritoDao.carritoActualizar(item)
    }
    suspend fun carritoEliminar(item: CarritoItem){
        carritoDao.carritoEliminar(item)
    }
    suspend fun carritoVaciar(usuarioId: Int){
        carritoDao.carritoVaciar(usuarioId)
    }
    suspend fun fusionarInvitado(usuarioId: Int){
        carritoDao.fusionarCarritoInvitado(usuarioId)
    }
}
