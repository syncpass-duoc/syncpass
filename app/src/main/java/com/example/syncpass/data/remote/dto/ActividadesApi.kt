package com.example.syncpass.data.remote.dto

import com.example.syncpass.data.local.entity.EventoEntity
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ActividadesApi {
    @GET("api/eventos")
    suspend fun listarEventos(): Response<List<EventoResponse>>

    @POST("api/eventos")
    suspend fun crearEvento(@Body request: EventoRequest): Response<EventoResponse>
}

data class EventoRequest(
    val creadoPorUsuarioId: Long,
    val titulo: String,
    val lugar: String,
    val fechaHoraMillis: Long,
    val maxCupos: Int,
    val latitud: Double? = null,
    val longitud: Double? = null
)

data class EventoResponse(
    val id: Long,
    val titulo: String,
    val lugar: String,
    val fechaHoraMillis: Long,
    val cantInscritos: Int,
    val maxCupos: Int,
    val latitud: Double? = null,
    val longitud: Double? = null
) {
    fun toEntity() = EventoEntity(
        id = Math.toIntExact(id),
        titulo = titulo,
        lugar = lugar,
        fechaHoraMillis = fechaHoraMillis,
        cantInscritos = cantInscritos,
        maxCupos = maxCupos,
        latitud = latitud,
        longitud = longitud
    )
}