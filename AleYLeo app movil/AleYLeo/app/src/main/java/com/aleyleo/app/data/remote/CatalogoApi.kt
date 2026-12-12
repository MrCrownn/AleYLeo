package com.aleyleo.app.data.remote

import com.aleyleo.app.data.remote.dto.CategoriaDto
import com.aleyleo.app.data.remote.dto.CategoriaRequest
import com.aleyleo.app.data.remote.dto.ProductoDto
import com.aleyleo.app.data.remote.dto.ProductoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CatalogoApi {
    @GET("catalogo/api/productos")
    suspend fun listar(): List<ProductoDto>
    @GET("catalogo/api/categorias")
    suspend fun listarCategorias(): List<CategoriaDto>

    @POST("catalogo/api/categorias")
    suspend fun crearCategoria(@Body request: CategoriaRequest): Response<Unit>

    @POST("catalogo/api/productos")
    suspend fun crear(@Body request: ProductoRequest): Response<Unit>

    @PUT("catalogo/api/productos/{id}")
    suspend fun actualizar (
        @Path("id") id:Long,
        @Body request: ProductoRequest
    ): Response<Unit>

    @DELETE("catalogo/api/productos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
    @DELETE("catalogo/api/categorias/{id}")
    suspend fun eliminarCategoria(@Path("id") id: Int): Response<Unit>

    @PUT("catalogo/api/productos/{id}/activo")
    suspend fun cambiarActivo(
        @Path("id") id: Long,
        @Query("valor") valor:Boolean
    ): Response<Unit>
}



