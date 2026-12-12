package com.aleyleo.app.data.remote

import com.aleyleo.app.session.SesionActual
import com.aleyleo.app.session.SessionEvents
import com.aleyleo.app.session.TokenStore
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {
    //10.0.2.2 es el localhost del pc visto desde el emulador
    //usamos 8090 porque el 8080 suele estar ocupado en los compus
    private const val BASE_URL = "http://10.0.2.2:8090/"

    /** Convierte una ruta relativa del backend (ej. /catalogo/images/x.webp) en URL completa. */
    fun urlCompleta(ruta: String): String {
        if (ruta.isBlank() || ruta.startsWith("http://") || ruta.startsWith("https://")) {
            return ruta
        }
        return BASE_URL.trimEnd('/') + "/" + ruta.trimStart('/')
    }
    private val http = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            val token = TokenStore.token()

            val builder = request.newBuilder()
            token?.let { builder.header("Authorization", "Bearer $it") }
            SesionActual.usuario.value?.id?.let {
                builder.header("X-User-Id", it.toString())
            }

            val response = chain.proceed(builder.build())

            if (response.code == 401 &&
                token != null &&
                !request.url.encodedPath.endsWith("/login")
            ) {
                TokenStore.limpiar()
                SesionActual.cerrar()
                SessionEvents.notificarExpirada()
            }

            response
        }
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val auditoria: AuditoriaApi by lazy{
        retrofit.create(AuditoriaApi::class.java)
    }
    val catalogo: CatalogoApi by lazy {
        retrofit.create(CatalogoApi::class.java)
    }
    val pedidos: PedidosApi by lazy{
        retrofit.create(PedidosApi::class.java)
    }
    val auth: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }
}