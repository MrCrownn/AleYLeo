package com.aleyleo.app.data.remote

import com.aleyleo.app.data.remote.dto.CrearSolicitudRequest
import com.aleyleo.app.data.remote.dto.SolicitudDto
import retrofit2.Response
import retrofit2.http.Body


import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
interface PedidosApi {

    @GET("pedidos/api/solicitudes")
    suspend fun listarTodas(): List<SolicitudDto>

    @GET("pedidos/api/solicitudes/usuario/{idUsuario}")
    suspend fun listarPorUsuario(
        @Path("idUsuario") idUsuario: Long): List<SolicitudDto>

    @PUT("pedidos/api/solicitudes/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Query("estado") estado: String
    ): Response<Unit>
    @POST("pedidos/api/solicitudes")
    suspend fun crear(@Body request: CrearSolicitudRequest): Response<Unit>
}