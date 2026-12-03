package com.example.my_app.viewmodel

import com.example.my_app.network.*

class SolicitudesRepository(
    private val solicitudesApi: SolicitudesApiService = RetrofitClient.solicitudesApi,
    private val externaApi: ExternaApiService = RetrofitClient.externaApi
) {
    suspend fun listarSolicitudes(): List<SolicitudDto> = solicitudesApi.obtenerSolicitudes()

    suspend fun enviarSolicitud(solicitud: SolicitudDto): SolicitudDto =
        solicitudesApi.crearSolicitud(solicitud)

    suspend fun aprobarSolicitud(solicitud: SolicitudDto): SolicitudDto {
        val id = solicitud.id ?: throw IllegalArgumentException("ID requerido")
        return solicitudesApi.actualizarSolicitud(id, solicitud.copy(estado = "Aprobada"))
    }

    suspend fun borrarSolicitud(id: Long): Boolean =
        solicitudesApi.eliminarSolicitud(id).isSuccessful

    suspend fun obtenerValorUF(): Double =
        externaApi.obtenerIndicadores().uf.valor
}