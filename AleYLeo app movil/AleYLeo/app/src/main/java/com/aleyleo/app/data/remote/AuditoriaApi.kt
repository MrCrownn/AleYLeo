package com.aleyleo.app.data.remote

import com.aleyleo.app.data.remote.dto.AuditoriaDto
import retrofit2.http.GET
import retrofit2.http.Query

interface AuditoriaApi {
    @GET("auditoria/api/auditoria/ultimos")
    suspend fun ultimos(@Query("limit") limit: Int =30):List<AuditoriaDto>
}