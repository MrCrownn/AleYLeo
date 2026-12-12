package com.aleyleo.app.data.remote
import com.aleyleo.app.data.remote.dto.ActualizarPerfilRequest
import retrofit2.http.PUT
import retrofit2.http.Path
import com.aleyleo.app.data.remote.dto.LoginRequest
import com.aleyleo.app.data.remote.dto.LoginResponse
import com.aleyleo.app.data.remote.dto.RegistroRequest
import com.aleyleo.app.data.remote.dto.UsuarioAdminDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {

    @POST("auth/api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/api/usuarios/registro")
    suspend fun registrar(@Body request: RegistroRequest): Response<Unit>

    @GET("auth/api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioAdminDto>
    @PUT("auth/api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Long,
        @Body request: ActualizarPerfilRequest
    ): UsuarioAdminDto

    @PUT("auth/api/usuarios/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id")id: Long,
        @Query("valor") valor: String
    ): Response<Unit>
}
