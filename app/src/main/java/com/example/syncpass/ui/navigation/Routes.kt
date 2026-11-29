package com.example.syncpass.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val HOME = "home"
    const val ESCANER = "escaner"
    const val PENDIENTES = "pendientes"
    const val CREAR_EVENTO = "crear_evento"
    const val DETALLE = "detalle/{id}"
    fun detalle(id: Int) = "detalle/$id"
    const val QR_ESCANEADO = "qr_escaneado"
}