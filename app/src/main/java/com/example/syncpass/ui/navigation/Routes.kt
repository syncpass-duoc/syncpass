package com.example.syncpass.ui.navigation

import com.example.syncpass.domain.model.TipoParticipante

object Routes {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val HOME_ESTUDIANTE = "home_estudiante"
    const val HOME_ASISTENTE = "home_asistente"

    const val ESCANER = "escaner"
    const val PENDIENTES = "pendientes"

    const val CREAR_EVENTO = "crear_evento"
    const val DETALLE = "detalle/{id}"
    const val QR_ESCANEADO = "qr_escaneado"

    const val MI_QR = "mi_qr/{eventoId}"
    fun detalle(id: Int) = "detalle/$id"
    fun miQr(eventoId: Int) = "mi_qr/{eventoId}"

    fun inicioPara(rol: TipoParticipante): String = when (rol) {
        TipoParticipante.DOCENTE -> HOME
        TipoParticipante.ESTUDIANTE -> HOME_ESTUDIANTE
        TipoParticipante.ASISTENTE -> HOME_ASISTENTE
    }
}
