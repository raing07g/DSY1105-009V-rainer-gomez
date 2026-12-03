package com.example.my_app.network

import retrofit2.Response
import retrofit2.http.*

interface SolicitudesApiService {
    @GET("api/solicitudes")
    suspend fun obtenerSolicitudes(): List<SolicitudDto>

    @POST("api/solicitudes")
    suspend fun crearSolicitud(@Body solicitud: SolicitudDto): SolicitudDto

    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(@Path("id") id: Long, @Body solicitud: SolicitudDto): SolicitudDto

    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: Long): Response<Unit>
}

interface ExternaApiService {
    @GET("api")
    suspend fun obtenerIndicadores(): MindicadorResponse
}